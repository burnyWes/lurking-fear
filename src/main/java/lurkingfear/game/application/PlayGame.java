package lurkingfear.game.application;

import java.util.List;
import java.util.Optional;
import lurkingfear.game.domain.Angle;
import lurkingfear.game.domain.Announcement;
import lurkingfear.game.domain.Button;
import lurkingfear.game.domain.Calendar;
import lurkingfear.game.domain.Clock;
import lurkingfear.game.domain.CompassDirection;
import lurkingfear.game.domain.DevicePlatform;
import lurkingfear.game.domain.DialMenu;
import lurkingfear.game.domain.Display;
import lurkingfear.game.domain.FieldNumber;
import lurkingfear.game.domain.Gesture;
import lurkingfear.game.domain.GestureRecognizer;
import lurkingfear.game.domain.GestureThresholds;
import lurkingfear.game.domain.Haptics;
import lurkingfear.game.domain.Heading;
import lurkingfear.game.domain.HeadingReference;
import lurkingfear.game.domain.HeadingSource;
import lurkingfear.game.domain.HeldKeys;
import lurkingfear.game.domain.Highscore;
import lurkingfear.game.domain.HighscoreStore;
import lurkingfear.game.domain.Inspection;
import lurkingfear.game.domain.Key;
import lurkingfear.game.domain.KeyboardHeading;
import lurkingfear.game.domain.Loadout;
import lurkingfear.game.domain.MainMenuItem;
import lurkingfear.game.domain.MapShift;
import lurkingfear.game.domain.MazeGenerator;
import lurkingfear.game.domain.MedikitUse;
import lurkingfear.game.domain.MenuChange;
import lurkingfear.game.domain.MenuEdges;
import lurkingfear.game.domain.Milliseconds;
import lurkingfear.game.domain.Moment;
import lurkingfear.game.domain.Music;
import lurkingfear.game.domain.MusicPlayer;
import lurkingfear.game.domain.PasswordStroke;
import lurkingfear.game.domain.PauseMenuItem;
import lurkingfear.game.domain.PlayerStatus;
import lurkingfear.game.domain.RandomRanking;
import lurkingfear.game.domain.RandomSetup;
import lurkingfear.game.domain.RandomSetupStore;
import lurkingfear.game.domain.Randomness;
import lurkingfear.game.domain.RecordScreen;
import lurkingfear.game.domain.ResultMenuItem;
import lurkingfear.game.domain.Round;
import lurkingfear.game.domain.RoundEnding;
import lurkingfear.game.domain.RoundScreen;
import lurkingfear.game.domain.RoundStatistics;
import lurkingfear.game.domain.RoundTime;
import lurkingfear.game.domain.Safe;
import lurkingfear.game.domain.ScreenSize;
import lurkingfear.game.domain.SettingsStore;
import lurkingfear.game.domain.Share;
import lurkingfear.game.domain.Sound;
import lurkingfear.game.domain.SoundCue;
import lurkingfear.game.domain.SoundStage;
import lurkingfear.game.domain.Speaker;
import lurkingfear.game.domain.SplashScreen;
import lurkingfear.game.domain.StoryLevel;
import lurkingfear.game.domain.StoryMenuItem;
import lurkingfear.game.domain.StoryPassword;
import lurkingfear.game.domain.TitleScreen;
import lurkingfear.game.domain.TouchOutcome;
import lurkingfear.game.domain.TouchSample;
import lurkingfear.game.domain.TouchSession;
import lurkingfear.game.domain.Turn;
import lurkingfear.game.domain.WalkDirection;

public final class PlayGame {

  private static final Announcement HOW_TO_OPEN_MENU_ON_IPHONE =
      new Announcement(
          "VoiceOver jetzt mit Dreifachklick ausschalten. Halte das iPhone vor dich und tippe,"
              + " um das Hauptmenü zu öffnen.");
  private static final Announcement HOW_TO_OPEN_MENU_ON_ANDROID =
      new Announcement(
          "TalkBack jetzt ausschalten, dazu beide Lautstärketasten drei Sekunden gedrückt"
              + " halten. Halte das Handy vor dich und tippe, um das Hauptmenü zu öffnen.");
  private static final Announcement HOW_TO_OPEN_MENU_ON_PC =
      new Announcement(
          "Screenreader jetzt ausschalten, bei NVDA mit NVDA plus Q. Drücke Enter, um das"
              + " Hauptmenü zu öffnen.");
  private static final Announcement MAIN_MENU = new Announcement("Hauptmenü.");
  private static final Angle ONE_NUMBER_CLOCKWISE = new Angle(6);
  private static final Angle ONE_NUMBER_ANTICLOCKWISE = new Angle(-6);

  private enum Phase {
    AWAITING_MENU,
    AWAITING_NEXT_LEVEL,
    BRIEFING,
    IN_MENU,
    IN_OPTIONS,
    IN_HIGHSCORE,
    IN_RANDOM_MENU,
    IN_STORY_MENU,
    ENTERING_PASSWORD,
    IN_RESULT,
    IN_ROUND,
    SUSPENDED,
    PAUSED,
    IN_SAFE,
    SAFE_OPENED
  }

  private final Speaker speaker;
  private final Display display;
  private final SoundStage stage;
  private final MusicPlayer music;
  private final HeadingSource headingSource;
  private final KeyboardHeading keyboardHeading = new KeyboardHeading();
  private final HeldKeys heldKeys = new HeldKeys();
  private final ControlScheme controls;
  private final Clock clock;
  private final Calendar calendar;
  private final HighscoreStore highscores;
  private final Randomness randomness;
  private final Announcement howToOpenMenu;
  private final OptionsScreen options;
  private final HighscoreScreen highscoreScreen;
  private final PauseScreen pauseScreen;
  private final RandomScreen randomScreen;
  private final StoryScreen storyScreen;
  private final PasswordScreen passwordScreen;
  private final ResultMenu resultMenu;
  private final SafeScreen safeScreen;
  private final EdgeHint edgeHint;
  private final TouchSession touches =
      new TouchSession(new GestureRecognizer(GestureThresholds.standard()));
  private final DialMenu<MainMenuItem> mainMenu =
      new DialMenu<>(MainMenuItem.fromLeftToRight(), MainMenuItem.front());
  private Phase phase = Phase.AWAITING_MENU;
  private Round round;
  private RoundTime roundTime;
  private HeadingReference roundFront;
  private PlayedLevel level;
  private Optional<StoryLevel> nextStoryLevel = Optional.empty();
  private Loadout carriedLoadout = Loadout.fresh();
  private PlayedLevel briefedLevel;
  private Loadout briefedLoadout = Loadout.fresh();
  private LevelBriefing briefing;
  private HeadingReference front;
  private HeadingReference mainMenuFront;
  private HeadingReference pauseFront;
  private Announcement awaitingInformation;
  private Optional<PlayerStatus> shownStatus = Optional.empty();
  private boolean walkingTouch;
  private boolean randomMenuOpenedFromMainMenu;
  private boolean mainMenuOpenedBefore;
  private Moment lastFrame = new Moment(0);
  private Angle pausedFacing = new Angle(0);
  private PauseOrigin pauseOrigin = PauseOrigin.ROUND;
  private Optional<FieldNumber> lastField = Optional.empty();
  private List<SoundCue> cuesAfterSpeech = List.of();

  public PlayGame(
      Speaker speaker,
      SoundStage stage,
      Haptics haptics,
      Display display,
      MusicPlayer music,
      SettingsStore settingsStore,
      HighscoreStore highscores,
      RandomSetupStore randomSetups,
      HeadingSource headingSource,
      Clock clock,
      Calendar calendar,
      Randomness randomness,
      DevicePlatform platform) {
    this.speaker = speaker;
    this.display = display;
    FeltSoundStage felt = new FeltSoundStage(stage, haptics, clock);
    this.stage = new SeenSoundStage(felt, display);
    MoodMusic moodMusic = new MoodMusic(music);
    this.music = moodMusic;
    this.controls = ControlScheme.of(platform);
    this.headingSource = platform.usesKeyboard() ? keyboardHeading : headingSource;
    this.clock = clock;
    this.calendar = calendar;
    this.highscores = highscores;
    this.randomness = randomness;
    this.howToOpenMenu = howToOpenMenuOn(platform);
    this.awaitingInformation = howToOpenMenu;
    this.options =
        new OptionsScreen(speaker, felt, moodMusic, display, settingsStore, clock, platform);
    this.highscoreScreen = new HighscoreScreen(speaker, felt, highscores, display, controls);
    this.pauseScreen = new PauseScreen(speaker, felt, display, controls);
    this.randomScreen = new RandomScreen(speaker, felt, display, randomSetups, controls);
    this.storyScreen = new StoryScreen(speaker, felt, display, controls);
    this.passwordScreen = new PasswordScreen(speaker, felt, display, controls);
    this.resultMenu = new ResultMenu(speaker, felt, display, controls);
    this.safeScreen = new SafeScreen(speaker, felt, display, controls);
    this.edgeHint = new EdgeHint(speaker, felt, clock);
  }

  public void begin() {
    options.restoreSettings();
    randomScreen.restoreSetup();
    awaitingInformation = howToOpenMenu;
    display.show(new SplashScreen());
    speaker.say(awaitingInformation);
  }

  public void onFrame() {
    switch (phase) {
      case AWAITING_MENU, AWAITING_NEXT_LEVEL, BRIEFING, ENTERING_PASSWORD, SUSPENDED -> {}
      case IN_SAFE -> openTheSafeWhen(safeScreen.rest(clock.now()));
      case SAFE_OPENED -> {
        if (!speaker.isSpeaking()) {
          continueTheRound();
        }
      }
      case IN_MENU, IN_HIGHSCORE, IN_RANDOM_MENU, IN_STORY_MENU, IN_RESULT -> followHeadingInMenu();
      case IN_OPTIONS -> {
        followHeadingInMenu();
        options.playDueSample();
      }
      case IN_ROUND -> {
        turnByHeldKeys();
        advanceRound();
      }
      case PAUSED -> {
        moveMapByHeldKeys();
        followHeadingInMenu();
      }
    }
    edgeHint.pace(activeMenuEdges());
  }

  private void followHeadingInMenu() {
    switch (phase) {
      case IN_MENU -> mainMenu.turnTo(currentHeading()).ifPresent(this::announce);
      case IN_OPTIONS -> options.turnTo(currentHeading());
      case IN_HIGHSCORE -> highscoreScreen.turnTo(currentHeading());
      case IN_RANDOM_MENU -> randomScreen.turnTo(currentHeading());
      case IN_STORY_MENU -> storyScreen.turnTo(currentHeading());
      case IN_RESULT -> resultMenu.turnTo(currentHeading());
      case PAUSED -> pauseScreen.turnTo(currentHeading());
      case AWAITING_MENU,
          AWAITING_NEXT_LEVEL,
          BRIEFING,
          ENTERING_PASSWORD,
          IN_ROUND,
          SUSPENDED,
          IN_SAFE,
          SAFE_OPENED -> {}
    }
  }

  public void onKeyPressed(Key key, boolean repeated) {
    if (repeated && !heldKeys.isHeld(key)) {
      return;
    }
    boolean newlyPressed = heldKeys.press(key);
    if (newlyPressed && isWalkingKey(key)) {
      walkAsHeld();
    }
    keyContext()
        .flatMap(context -> KeyboardControls.commandFor(key, context, !newlyPressed))
        .ifPresent(this::perform);
  }

  public void onKeyReleased(Key key) {
    heldKeys.release(key);
    if (isWalkingKey(key)) {
      walkAsHeld();
    }
  }

  public void onKeysReleased() {
    heldKeys.releaseAll();
    if (phase == Phase.IN_ROUND) {
      round.stopWalking();
    }
  }

  private static boolean isWalkingKey(Key key) {
    return key == Key.ARROW_UP || key == Key.ARROW_DOWN;
  }

  private void walkAsHeld() {
    if (phase != Phase.IN_ROUND) {
      return;
    }
    heldKeys
        .walkDirection()
        .filter(direction -> round.allowsWalking())
        .ifPresentOrElse(
            direction -> round.startWalking(roundNow(), direction), round::stopWalking);
  }

  private Optional<KeyContext> keyContext() {
    return switch (phase) {
      case AWAITING_MENU ->
          Optional.of(mainMenuOpenedBefore ? KeyContext.AWAITING : KeyContext.SPLASH);
      case AWAITING_NEXT_LEVEL, BRIEFING -> Optional.of(KeyContext.AWAITING);
      case IN_MENU -> Optional.of(KeyContext.MAIN_MENU);
      case IN_OPTIONS, IN_RANDOM_MENU -> Optional.of(KeyContext.ADJUSTABLE_MENU);
      case IN_HIGHSCORE, IN_STORY_MENU, IN_RESULT -> Optional.of(KeyContext.PLAIN_MENU);
      case ENTERING_PASSWORD -> Optional.of(KeyContext.PASSWORD_ENTRY);
      case IN_ROUND -> Optional.of(KeyContext.ROUND);
      case PAUSED -> Optional.of(KeyContext.PAUSE);
      case IN_SAFE -> Optional.of(KeyContext.SAFE);
      case SUSPENDED, SAFE_OPENED -> Optional.empty();
    };
  }

  private void perform(KeyCommand command) {
    switch (command) {
      case CONFIRM -> confirmInPhase();
      case INFORM -> inform();
      case BACK -> goBack();
      case STEP_LEFT -> step(Turn.LEFT);
      case STEP_RIGHT -> step(Turn.RIGHT);
      case RAISE -> raiseSelected();
      case LOWER -> lowerSelected();
      case SHOOT -> whileRoundRuns(this::shoot);
      case RELOAD -> whileRoundRuns(this::reload);
      case SWITCH_WEAPON -> whileRoundRuns(this::switchWeapon);
      case USE_MEDIKIT -> whileRoundRuns(this::useMedikit);
      case PAUSE -> pauseInPhase();
      case DESCRIBE_SURROUNDINGS -> describeSurroundings();
      case REPEAT_HINT -> repeatLastHint();
      case STROKE_UP -> enter(PasswordStroke.UP);
      case STROKE_DOWN -> enter(PasswordStroke.DOWN);
      case STROKE_LEFT -> enter(PasswordStroke.LEFT);
      case STROKE_RIGHT -> enter(PasswordStroke.RIGHT);
      case TURN_DIAL_LEFT -> turnDial(ONE_NUMBER_ANTICLOCKWISE);
      case TURN_DIAL_RIGHT -> turnDial(ONE_NUMBER_CLOCKWISE);
      case LEAVE_SAFE -> leaveSafe();
    }
  }

  private void pauseInPhase() {
    if (phase == Phase.IN_SAFE) {
      pauseAtTheSafe();
    } else {
      whileRoundRuns(this::pause);
    }
  }

  private void whileRoundRuns(Runnable action) {
    if (phase == Phase.IN_ROUND && !round.isOver()) {
      action.run();
    }
  }

  private void step(Turn turn) {
    if (activeMenuCanStep(turn)) {
      keyboardHeading.turn(turn, new Angle(DialMenu.ITEM_WIDTH));
      followHeadingInMenu();
    } else {
      repeatSelected();
    }
  }

  private boolean activeMenuCanStep(Turn turn) {
    return switch (phase) {
      case IN_MENU -> mainMenu.canStep(turn);
      case IN_OPTIONS -> options.canStep(turn);
      case IN_HIGHSCORE -> highscoreScreen.canStep(turn);
      case IN_RANDOM_MENU -> randomScreen.canStep(turn);
      case IN_STORY_MENU -> storyScreen.canStep(turn);
      case IN_RESULT -> resultMenu.canStep(turn);
      case PAUSED -> pauseScreen.canStep(turn);
      case AWAITING_MENU,
          AWAITING_NEXT_LEVEL,
          BRIEFING,
          ENTERING_PASSWORD,
          IN_ROUND,
          SUSPENDED,
          IN_SAFE,
          SAFE_OPENED ->
          false;
    };
  }

  private MenuEdges activeMenuEdges() {
    return switch (phase) {
      case IN_MENU -> mainMenu.edges();
      case IN_OPTIONS -> options.edges();
      case IN_HIGHSCORE -> highscoreScreen.edges();
      case IN_RANDOM_MENU -> randomScreen.edges();
      case IN_STORY_MENU -> storyScreen.edges();
      case IN_RESULT -> resultMenu.edges();
      case PAUSED -> pauseScreen.edges();
      case AWAITING_MENU,
          AWAITING_NEXT_LEVEL,
          BRIEFING,
          ENTERING_PASSWORD,
          IN_ROUND,
          SUSPENDED,
          IN_SAFE,
          SAFE_OPENED ->
          MenuEdges.NONE;
    };
  }

  private void repeatSelected() {
    switch (phase) {
      case IN_MENU ->
          speaker.say(
              new Announcement(
                  mainMenu.selected().map(PlayGame::nameOf).orElse(SpokenMenu.NOTHING_SELECTED)));
      case IN_OPTIONS -> options.repeatSelected();
      case IN_HIGHSCORE -> highscoreScreen.repeatSelected();
      case IN_RANDOM_MENU -> randomScreen.repeatSelected();
      case IN_STORY_MENU -> storyScreen.repeatSelected();
      case IN_RESULT -> resultMenu.repeatSelected();
      case PAUSED -> pauseScreen.repeatSelected();
      case AWAITING_MENU,
          AWAITING_NEXT_LEVEL,
          BRIEFING,
          ENTERING_PASSWORD,
          IN_ROUND,
          SUSPENDED,
          IN_SAFE,
          SAFE_OPENED -> {}
    }
  }

  private void raiseSelected() {
    switch (phase) {
      case IN_OPTIONS -> options.raiseSelected();
      case IN_RANDOM_MENU -> randomScreen.raiseSelected();
      case AWAITING_MENU,
          AWAITING_NEXT_LEVEL,
          BRIEFING,
          IN_MENU,
          IN_HIGHSCORE,
          IN_STORY_MENU,
          ENTERING_PASSWORD,
          IN_RESULT,
          IN_ROUND,
          SUSPENDED,
          PAUSED,
          IN_SAFE,
          SAFE_OPENED -> {}
    }
  }

  private void lowerSelected() {
    switch (phase) {
      case IN_OPTIONS -> options.lowerSelected();
      case IN_RANDOM_MENU -> randomScreen.lowerSelected();
      case AWAITING_MENU,
          AWAITING_NEXT_LEVEL,
          BRIEFING,
          IN_MENU,
          IN_HIGHSCORE,
          IN_STORY_MENU,
          ENTERING_PASSWORD,
          IN_RESULT,
          IN_ROUND,
          SUSPENDED,
          PAUSED,
          IN_SAFE,
          SAFE_OPENED -> {}
    }
  }

  private void goBack() {
    switch (phase) {
      case IN_MENU -> speaker.say(mainMenuWithSelection());
      case IN_OPTIONS -> returnFromOptions();
      case IN_HIGHSCORE -> returnToMainMenu();
      case IN_RANDOM_MENU -> returnFromRandomMenu();
      case IN_STORY_MENU -> returnToMainMenu();
      case ENTERING_PASSWORD -> returnToStoryMenu();
      case IN_RESULT -> confirmInResult(resultMenu.escapeTarget());
      case PAUSED -> continueFromPause();
      case AWAITING_MENU,
          AWAITING_NEXT_LEVEL,
          BRIEFING,
          IN_ROUND,
          SUSPENDED,
          IN_SAFE,
          SAFE_OPENED -> {}
    }
  }

  private void describeSurroundings() {
    if (phase == Phase.PAUSED) {
      pauseScreen.describeSurroundings(options.directions());
    }
  }

  private void repeatLastHint() {
    if (phase != Phase.PAUSED) {
      return;
    }
    speaker.say(
        lastField
            .flatMap(field -> playedStoryLevel().map(story -> spokenField(story, field)))
            .orElse(SpokenFields.NO_HINT_YET));
  }

  private Optional<StoryLevel> playedStoryLevel() {
    return level instanceof PlayedLevel.Story story ? Optional.of(story.level()) : Optional.empty();
  }

  private Announcement spokenField(StoryLevel story, FieldNumber field) {
    return SpokenFields.of(story, field, options.mood());
  }

  private void speakField(FieldNumber field) {
    playedStoryLevel()
        .ifPresent(story -> {
          lastField = Optional.of(field);
          speaker.say(spokenField(story, field));
        });
  }

  private void turnByHeldKeys() {
    Milliseconds elapsed = sinceLastFrame();
    heldKeys
        .turn()
        .ifPresent(turn ->
            keyboardHeading.turn(
                turn, options.turnSpeed().angleAfter(elapsed, heldKeys.isHeld(Key.SHIFT))));
  }

  private void moveMapByHeldKeys() {
    double seconds = sinceLastFrame().seconds();
    MapShift shift = heldKeys.mapShift();
    if (!shift.isNone()) {
      pauseScreen.shift(shift, seconds);
    }
    heldKeys.zoomDirection().ifPresent(direction -> pauseScreen.zoom(direction, seconds));
  }

  private Milliseconds sinceLastFrame() {
    Moment now = clock.now();
    Milliseconds elapsed = now.since(lastFrame);
    lastFrame = now;
    return elapsed;
  }

  private void restartFrameTiming() {
    lastFrame = clock.now();
  }

  private void faceSubmenuFrontAgain() {
    keyboardHeading.faceAgain(front.startFacing());
  }

  public void onHidden() {
    if (phase == Phase.IN_ROUND && !round.isOver()) {
      suspendRound();
    }
  }

  public void onVisible() {
    if (phase == Phase.SUSPENDED) {
      openPause(PauseOrigin.ROUND);
    }
  }

  public void onFingerDown(int finger, TouchSample sample, ScreenSize screen) {
    respondTo(touches.fingerDown(finger, sample, screen));
  }

  public void onFingerMoved(int finger, TouchSample sample, ScreenSize screen) {
    respondTo(touches.fingerMoved(finger, sample, screen));
  }

  public void onFingerUp(int finger, TouchSample sample, ScreenSize screen) {
    respondTo(touches.fingerUp(finger, sample, screen));
  }

  public void onFingerCancelled(int finger) {
    respondTo(touches.fingerCancelled(finger));
  }

  private void respondTo(List<TouchOutcome> outcomes) {
    boolean holdWalked = false;
    for (TouchOutcome outcome : outcomes) {
      switch (outcome) {
        case TouchOutcome.HoldStarted hold -> startWalkingFrom(hold.start(), hold.screen());
        case TouchOutcome.HoldEnded ended -> holdWalked = stopWalkingTouch();
        case TouchOutcome.Recognized recognized -> {
          if (!holdWalked) {
            respondTo(recognized.gesture());
          }
        }
        case TouchOutcome.Panned panned -> {
          if (phase == Phase.PAUSED) {
            pauseScreen.pan(panned);
          }
        }
        case TouchOutcome.Pinched pinched -> {
          if (phase == Phase.PAUSED) {
            pauseScreen.pinch(pinched);
          }
        }
        case TouchOutcome.Rotated rotated -> turnDial(rotated.turned());
      }
    }
  }

  private void startWalkingFrom(TouchSample start, ScreenSize screen) {
    if (phase != Phase.IN_ROUND || !round.allowsWalking()) {
      return;
    }
    if (screen.isInTopQuarter(start)) {
      startWalking(WalkDirection.FORWARD);
    } else if (screen.isInBottomQuarter(start)) {
      startWalking(WalkDirection.BACKWARD);
    }
  }

  private void startWalking(WalkDirection direction) {
    round.startWalking(roundNow(), direction);
    walkingTouch = true;
  }

  private boolean stopWalkingTouch() {
    if (!walkingTouch) {
      return false;
    }
    walkingTouch = false;
    round.stopWalking();
    return true;
  }

  private void respondTo(Gesture gesture) {
    if (phase == Phase.ENTERING_PASSWORD) {
      respondInPasswordEntry(gesture);
      return;
    }
    if (gesture == Gesture.SWIPE_UP) {
      inform();
      return;
    }
    switch (phase) {
      case AWAITING_MENU,
          AWAITING_NEXT_LEVEL,
          BRIEFING,
          IN_MENU,
          IN_HIGHSCORE,
          IN_STORY_MENU,
          IN_RESULT -> {
        if (gesture.isTap()) {
          confirmInPhase();
        }
      }
      case IN_OPTIONS -> {
        if (gesture.isTap()) {
          confirmInPhase();
        } else {
          options.respondTo(gesture);
        }
      }
      case IN_RANDOM_MENU -> {
        if (gesture.isTap()) {
          confirmInPhase();
        } else {
          randomScreen.respondTo(gesture);
        }
      }
      case IN_ROUND -> respondInRound(gesture);
      case IN_SAFE -> respondAtTheSafe(gesture);
      case ENTERING_PASSWORD, SUSPENDED, SAFE_OPENED -> {}
      case PAUSED -> {
        if (gesture == Gesture.TWO_FINGER_TAP) {
          describeSurroundings();
        } else if (gesture == Gesture.SWIPE_DOWN) {
          repeatLastHint();
        } else if (gesture.isTap()) {
          confirmInPhase();
        }
      }
    }
  }

  private void confirmInPhase() {
    switch (phase) {
      case AWAITING_MENU -> openMainMenu();
      case AWAITING_NEXT_LEVEL ->
          nextStoryLevel.ifPresent(next ->
              openBriefing(new PlayedLevel.Story(next, StoryArrival.REACHED), carriedLoadout));
      case BRIEFING -> {
        speaker.silence();
        startRound(briefedLevel, briefedLoadout);
      }
      case IN_MENU -> confirmSelection();
      case IN_OPTIONS -> confirmInOptions();
      case IN_HIGHSCORE -> confirmInHighscore();
      case IN_RANDOM_MENU -> confirmInRandomMenu();
      case IN_STORY_MENU -> confirmInStoryMenu();
      case IN_RESULT ->
          resultMenu
              .selected()
              .ifPresentOrElse(
                  this::confirmInResult,
                  () -> speaker.say(new Announcement(SpokenMenu.NOTHING_SELECTED)));
      case ENTERING_PASSWORD, IN_ROUND, SUSPENDED, IN_SAFE, SAFE_OPENED -> {}
      case PAUSED ->
          pauseScreen
              .selected()
              .ifPresentOrElse(
                  this::confirmInPause,
                  () -> speaker.say(new Announcement(SpokenMenu.NOTHING_SELECTED)));
    }
  }

  private void confirmInResult(ResultMenuItem item) {
    switch (item) {
      case RETRY -> {
        speaker.silence();
        startRound(briefedLevel, briefedLoadout);
      }
      case RANDOM_MENU -> {
        stage.play(SoundCue.atListener(Sound.MENU_CLOSE));
        openRandomMenuAfterRound();
      }
      case MAIN_MENU -> {
        stage.play(SoundCue.atListener(Sound.MENU_CLOSE));
        openMainMenu();
      }
    }
  }

  private void confirmInOptions() {
    if (options.isBackSelected()) {
      returnFromOptions();
    } else {
      options.switchSelected();
    }
  }

  private void returnFromOptions() {
    options.close();
    switch (options.origin()) {
      case MAIN_MENU -> returnToMainMenu();
      case PAUSE -> returnToPause();
    }
  }

  private void confirmInHighscore() {
    if (highscoreScreen.isBackSelected()) {
      returnToMainMenu();
    } else {
      highscoreScreen.repeatSelected();
    }
  }

  private void confirmInRandomMenu() {
    if (randomScreen.isBackSelected()) {
      returnFromRandomMenu();
    } else if (randomScreen.isStartSelected()) {
      stage.play(SoundCue.atListener(Sound.MENU_OPEN));
      RandomSetup setup = randomScreen.setup();
      openBriefing(
          new PlayedLevel.Random(
              MazeGenerator.generate(
                  setup.size(),
                  setup.rollZombies(randomness),
                  setup.rollDogs(randomness),
                  randomness),
              setup),
          Loadout.fresh());
    } else {
      randomScreen.confirmSelected();
    }
  }

  private void openStoryMenu() {
    leaveMainMenuFor(Phase.IN_STORY_MENU);
    storyScreen.open();
  }

  private void confirmInStoryMenu() {
    storyScreen
        .selected()
        .ifPresentOrElse(
            this::confirmInStoryMenu,
            () -> speaker.say(new Announcement(SpokenMenu.NOTHING_SELECTED)));
  }

  private void confirmInStoryMenu(StoryMenuItem item) {
    switch (item) {
      case BACK -> returnToMainMenu();
      case LOAD -> openPasswordEntry();
      case NEW_GAME -> {
        stage.play(SoundCue.atListener(Sound.MENU_OPEN));
        openBriefing(
            new PlayedLevel.Story(StoryLevel.ONE, StoryArrival.NEW_GAME),
            StoryLevel.ONE.startLoadout());
      }
    }
  }

  private void openPasswordEntry() {
    stage.play(SoundCue.atListener(Sound.MENU_OPEN));
    phase = Phase.ENTERING_PASSWORD;
    passwordScreen.open();
  }

  private void respondInPasswordEntry(Gesture gesture) {
    if (gesture.isTap()) {
      returnToStoryMenu();
    } else {
      PasswordStroke.ofGesture(gesture).ifPresent(this::enter);
    }
  }

  private void enter(PasswordStroke stroke) {
    if (phase == Phase.ENTERING_PASSWORD) {
      passwordScreen.enter(stroke).ifPresent(this::load);
    }
  }

  private void load(StoryPassword password) {
    StoryLevel.unlockedBy(password)
        .ifPresentOrElse(
            unlocked -> {
              stage.play(SoundCue.atListener(Sound.MENU_OPEN));
              openBriefing(
                  new PlayedLevel.Story(unlocked, StoryArrival.LOADED), unlocked.startLoadout());
            },
            passwordScreen::reject);
  }

  private void returnToStoryMenu() {
    stage.play(SoundCue.atListener(Sound.MENU_CLOSE));
    phase = Phase.IN_STORY_MENU;
    storyScreen.resumeAt(currentHeading());
  }

  private void returnFromRandomMenu() {
    if (randomMenuOpenedFromMainMenu) {
      returnToMainMenu();
    } else {
      stage.play(SoundCue.atListener(Sound.MENU_CLOSE));
      openMainMenu();
    }
  }

  private void openRandomMenuAfterRound() {
    fixFront();
    randomMenuOpenedFromMainMenu = false;
    phase = Phase.IN_RANDOM_MENU;
    music.play(Music.MENU);
    randomScreen.open(options.mood());
  }

  private void openRandomMenu() {
    leaveMainMenuFor(Phase.IN_RANDOM_MENU);
    randomMenuOpenedFromMainMenu = true;
    randomScreen.open(options.mood());
  }

  private void respondInRound(Gesture gesture) {
    if (round.isOver()) {
      return;
    }
    switch (gesture) {
      case SWIPE_DOWN -> shoot();
      case SWIPE_RIGHT -> reload();
      case SWIPE_LEFT -> switchWeapon();
      case TWO_FINGER_TAP -> pause();
      case TWO_FINGER_SWIPE_UP -> useMedikit();
      case SWIPE_UP, TAP_TOP, TAP_BOTTOM -> {}
    }
  }

  private void shoot() {
    play(round.shoot(currentHeading().direction(), roundNow()));
    showRoundIfChanged();
  }

  private void reload() {
    play(round.reload(roundNow()));
    showRoundIfChanged();
  }

  private void switchWeapon() {
    if (!round.hasSecondWeapon()) {
      speaker.say(SpokenStatus.onlyOneWeapon(options.mood()));
      return;
    }
    play(round.switchWeapon(roundNow()));
    showRoundIfChanged();
  }

  private void useMedikit() {
    MedikitUse use = round.useMedikit();
    play(use.cues());
    SpokenMedikit.of(use, options.mood()).ifPresent(speaker::say);
    showRoundIfChanged();
  }

  private void pause() {
    suspendRound();
    openPause(PauseOrigin.ROUND);
  }

  private void suspendRound() {
    holdRound();
    phase = Phase.SUSPENDED;
  }

  private void holdRound() {
    round.stopWalking();
    stage.hum(List.of());
    stage.ambience(List.of());
    display.glow(List.of());
    roundTime.pause(clock.now());
    music.muffle();
    pausedFacing = currentHeading().direction();
  }

  private void openPause(PauseOrigin origin) {
    pauseOrigin = origin;
    roundFront = front;
    fixFront();
    restartFrameTiming();
    phase = Phase.PAUSED;
    pauseScreen.open(pausedMap(), playedStoryLevel().isPresent());
  }

  private void continueFromPause() {
    switch (pauseOrigin) {
      case ROUND -> resumeRound();
      case SAFE -> returnToTheSafe();
    }
  }

  private void enterTheSafe(Safe safe) {
    holdRound();
    phase = Phase.IN_SAFE;
    safeScreen.open(safe);
  }

  private void respondAtTheSafe(Gesture gesture) {
    switch (gesture) {
      case SWIPE_DOWN -> leaveSafe();
      case TWO_FINGER_TAP -> pauseAtTheSafe();
      case SWIPE_UP, SWIPE_LEFT, SWIPE_RIGHT, TAP_TOP, TAP_BOTTOM, TWO_FINGER_SWIPE_UP -> {}
    }
  }

  private void turnDial(Angle by) {
    if (phase != Phase.IN_SAFE) {
      return;
    }
    openTheSafeWhen(safeScreen.turn(by, clock.now()));
  }

  private void openTheSafeWhen(boolean cracked) {
    if (cracked) {
      round.openSafe(roundNow());
      safeScreen.announceOpenedIn(level, options.mood());
      phase = Phase.SAFE_OPENED;
    }
  }

  private void leaveSafe() {
    if (phase != Phase.IN_SAFE) {
      return;
    }
    stage.play(SoundCue.atListener(Sound.MENU_CLOSE));
    round.leaveSafe();
    continueTheRound();
  }

  private void pauseAtTheSafe() {
    openPause(PauseOrigin.SAFE);
  }

  private void returnToTheSafe() {
    stage.play(SoundCue.atListener(Sound.MENU_CLOSE));
    faceSubmenuFrontAgain();
    front = roundFront;
    restartFrameTiming();
    phase = Phase.IN_SAFE;
    safeScreen.resume();
  }

  private void continueTheRound() {
    roundTime.resume(clock.now());
    music.unmuffle();
    restartFrameTiming();
    round.settleAim();
    phase = Phase.IN_ROUND;
    showRound();
  }

  private Optional<PausedMap> pausedMap() {
    return level.hasMap()
        ? Optional.of(
            new PausedMap(
                round.exploredMap(),
                round.playerPosition(),
                pausedFacing,
                round.pingingGoalTiles(),
                playedStoryLevel().map(story -> round.remainingFindAreas())))
        : Optional.empty();
  }

  private void confirmInPause(PauseMenuItem item) {
    switch (item) {
      case CONTINUE -> continueFromPause();
      case OPTIONS -> openOptionsFromPause();
      case MAIN_MENU -> {
        stage.play(SoundCue.atListener(Sound.MENU_CLOSE));
        music.unmuffle();
        openMainMenu();
      }
    }
  }

  private void openOptionsFromPause() {
    stage.play(SoundCue.atListener(Sound.MENU_OPEN));
    pauseFront = front;
    fixFront();
    phase = Phase.IN_OPTIONS;
    options.open(OptionsOrigin.PAUSE);
  }

  private void returnToPause() {
    stage.play(SoundCue.atListener(Sound.MENU_CLOSE));
    faceSubmenuFrontAgain();
    front = pauseFront;
    restartFrameTiming();
    phase = Phase.PAUSED;
    pauseScreen.resumeAt(currentHeading());
  }

  private void resumeRound() {
    stage.play(SoundCue.atListener(Sound.MENU_CLOSE));
    roundTime.resume(clock.now());
    music.unmuffle();
    faceSubmenuFrontAgain();
    front = roundFront;
    restartFrameTiming();
    round.settleAim();
    phase = Phase.IN_ROUND;
    showRound();
    speaker.say(new Announcement(SpokenPause.CONTINUED));
  }

  private void inform() {
    switch (phase) {
      case AWAITING_MENU, AWAITING_NEXT_LEVEL -> speaker.say(awaitingInformation);
      case BRIEFING -> readBriefing();
      case IN_MENU -> speaker.say(describeMainMenu());
      case IN_OPTIONS -> options.describe();
      case IN_HIGHSCORE -> highscoreScreen.describe();
      case IN_RANDOM_MENU -> randomScreen.describe();
      case IN_STORY_MENU -> storyScreen.describe();
      case ENTERING_PASSWORD -> passwordScreen.describe();
      case IN_RESULT -> resultMenu.describe();
      case IN_ROUND -> {
        if (!round.isOver()) {
          inspectOrTellTheStatus();
        }
      }
      case SUSPENDED, SAFE_OPENED -> {}
      case PAUSED -> pauseScreen.describe(roundStatus());
      case IN_SAFE -> safeScreen.describe();
    }
  }

  private Announcement describeMainMenu() {
    return MAIN_MENU.then(
        mainMenu
            .selected()
            .map(
                item -> new Announcement(nameOf(item) + ".").then(SpokenMenu.howToChoose(controls)))
            .orElse(new Announcement(SpokenMenu.NOTHING_SELECTED)));
  }

  private void inspectOrTellTheStatus() {
    Optional<StoryLevel> story = playedStoryLevel();
    Optional<Inspection> inspection =
        story.flatMap(unused -> round.inspect(currentHeading().direction()));
    if (inspection.isEmpty()) {
      speaker.say(describeRound());
      return;
    }
    speaker.say(SpokenInspection.of(story.get(), inspection.get(), options.mood(), controls));
    cuesAfterSpeech = inspection.get().pickupCues();
  }

  private void playCuesWaitingForSpeech() {
    if (!cuesAfterSpeech.isEmpty() && !speaker.isSpeaking()) {
      play(cuesAfterSpeech);
      cuesAfterSpeech = List.of();
    }
  }

  private Announcement describeRound() {
    Announcement status = roundStatus();
    return level instanceof PlayedLevel.Tutorial
        ? new Announcement(SpokenControls.fighting(controls)).then(status)
        : status;
  }

  private Announcement roundStatus() {
    return SpokenStatus.of(round.status(roundNow()), options.mood());
  }

  private void announce(MenuChange<MainMenuItem> change) {
    display.slide(mainMenuScreen(), change.turn());
    if (change instanceof MenuChange.Selected<MainMenuItem> selected) {
      stage.play(SoundCue.atListener(Sound.MENU_SELECT));
      speaker.say(new Announcement(nameOf(selected.item())));
    } else {
      stage.play(SoundCue.atListener(Sound.MENU_UNSELECT));
    }
  }

  private void openMainMenu() {
    fixFront();
    mainMenuOpenedBefore = true;
    mainMenu.open();
    showMainMenu();
    phase = Phase.IN_MENU;
    music.play(Music.MENU);
    speaker.say(
        MAIN_MENU
            .then(SpokenMenu.howToChooseAndRepeat(controls))
            .then(nameOf(MainMenuItem.front())));
  }

  private void showMainMenu() {
    display.show(mainMenuScreen());
  }

  private TitleScreen mainMenuScreen() {
    return new TitleScreen(
        mainMenu.selected().map(item -> Button.labeled(nameOf(item)).withEdges(mainMenu.edges())));
  }

  private void confirmSelection() {
    mainMenu
        .selected()
        .ifPresentOrElse(
            this::confirm, () -> speaker.say(new Announcement(SpokenMenu.NOTHING_SELECTED)));
  }

  private void confirm(MainMenuItem item) {
    stage.play(SoundCue.atListener(Sound.MENU_OPEN));
    switch (item) {
      case TUTORIAL -> openBriefing(new PlayedLevel.Tutorial(), Loadout.fresh());
      case STORY -> openStoryMenu();
      case RANDOM -> openRandomMenu();
      case ARCADE -> openBriefing(new PlayedLevel.Arcade(), Loadout.fresh());
      case HIGHSCORE -> openHighscore();
      case OPTIONS -> openOptions();
    }
  }

  private void openHighscore() {
    leaveMainMenuFor(Phase.IN_HIGHSCORE);
    highscoreScreen.open(options.mood());
  }

  private void openOptions() {
    leaveMainMenuFor(Phase.IN_OPTIONS);
    options.open(OptionsOrigin.MAIN_MENU);
  }

  private void leaveMainMenuFor(Phase submenu) {
    mainMenuFront = front;
    fixFront();
    phase = submenu;
  }

  private void returnToMainMenu() {
    stage.play(SoundCue.atListener(Sound.MENU_CLOSE));
    faceSubmenuFrontAgain();
    front = mainMenuFront;
    mainMenu.resumeAt(currentHeading());
    showMainMenu();
    phase = Phase.IN_MENU;
    speaker.say(mainMenuWithSelection());
  }

  private Announcement mainMenuWithSelection() {
    return MAIN_MENU.then(
        mainMenu.selected().map(PlayGame::nameOf).orElse(SpokenMenu.NOTHING_SELECTED));
  }

  private void openBriefing(PlayedLevel chosen, Loadout loadout) {
    briefedLevel = chosen;
    briefedLoadout = loadout;
    briefing = LevelBriefing.of(chosen, options.mood(), controls);
    awaitingInformation = briefing.spoken();
    phase = Phase.BRIEFING;
    music.play(Music.BRIEFING);
    readBriefing();
  }

  private void readBriefing() {
    display.show(briefing.shownAt(options.speechRate()));
    speaker.say(awaitingInformation);
  }

  private void startRound(PlayedLevel chosen, Loadout loadout) {
    fixFront(chosen.startFacing());
    level = chosen;
    nextStoryLevel = Optional.empty();
    carriedLoadout = Loadout.fresh();
    lastField = Optional.empty();
    cuesAfterSpeech = List.of();
    roundTime = RoundTime.startingAt(clock.now());
    restartFrameTiming();
    round = chosen.startAt(roundNow(), randomness, loadout);
    phase = Phase.IN_ROUND;
    showRound();
    music.play(chosen.music());
    stage.placeListener(round.playerPosition());
    stage.face(currentHeading());
    play(round.advance(roundNow(), currentHeading().direction()));
  }

  private void advanceRound() {
    stage.face(currentHeading());
    if (round.awaitsFieldSpeech() && !speaker.isSpeaking()) {
      round.fieldSpoken(roundNow());
    }
    boolean wasRunning = !round.isOver();
    List<SoundCue> cues = round.advance(roundNow(), currentHeading().direction());
    stage.placeListener(round.playerPosition());
    play(cues);
    playCuesWaitingForSpeech();
    round.fieldToSpeak().ifPresent(this::speakField);
    round.emitterPositions().forEach(stage::follow);
    stage.hum(round.wallHums());
    stage.ambience(round.ambience());
    display.glow(round.windowGlows(currentHeading()));
    showRoundIfChanged();
    if (wasRunning) {
      round.ending().ifPresent(this::playMusicFor);
    }
    if (!round.isOver()) {
      round.safeReached().ifPresent(this::enterTheSafe);
    }
    if (round.statisticsDue(roundNow())) {
      RoundStatistics statistics = round.statistics();
      Share exploration = round.exploredMap().exploration();
      Optional<RandomRanking> ranking = level.rankingOf(statistics, exploration);
      Optional<Share> shownExploration = level.shownExplorationOf(exploration);
      Announcement spoken =
          SpokenStatistics.of(
              statistics,
              isNewHighscore(statistics),
              options.mood(),
              level,
              controls,
              ranking,
              shownExploration);
      RecordScreen record =
          new RecordScreen(
              ShownResult.headingOf(statistics.ending(), level),
              ShownRecord.highlightOf(ranking),
              ShownRecord.rowsOf(statistics, options.mood(), level, ranking, shownExploration));
      playResultMusicAfter(statistics.ending());
      nextStoryLevel = storyLevelAfter(statistics.ending());
      if (nextStoryLevel.isPresent()) {
        carriedLoadout = round.loadout(roundNow());
        awaitNextLevel(record, spoken);
      } else {
        openResultMenu(record, spoken);
      }
    }
  }

  private void awaitNextLevel(RecordScreen record, Announcement spoken) {
    awaitingInformation = spoken;
    display.show(record);
    speaker.say(spoken);
    phase = Phase.AWAITING_NEXT_LEVEL;
  }

  private void openResultMenu(RecordScreen record, Announcement spoken) {
    fixFront();
    phase = Phase.IN_RESULT;
    resultMenu.open(record, spoken, level instanceof PlayedLevel.Random);
  }

  private Optional<StoryLevel> storyLevelAfter(RoundEnding ending) {
    if (ending != RoundEnding.EXIT_REACHED) {
      return Optional.empty();
    }
    return level instanceof PlayedLevel.Story story ? story.level().next() : Optional.empty();
  }

  private void showRound() {
    PlayerStatus status = round.status(roundNow());
    shownStatus = Optional.of(status);
    display.show(new RoundScreen(status));
  }

  private void showRoundIfChanged() {
    if (!shownStatus.equals(Optional.of(round.status(roundNow())))) {
      showRound();
    }
  }

  private boolean isNewHighscore(RoundStatistics statistics) {
    if (!level.countsForTheHighscore()
        || !highscores.load().map(best -> best.isBeatenBy(statistics)).orElse(true)) {
      return false;
    }
    highscores.save(new Highscore(statistics, calendar.today()));
    return true;
  }

  private void playMusicFor(RoundEnding ending) {
    switch (ending) {
      case PLAYER_KILLED -> music.play(Music.GAME_OVER);
      case CLEARED, EXIT_REACHED -> music.stop();
    }
  }

  private void playResultMusicAfter(RoundEnding ending) {
    switch (ending) {
      case PLAYER_KILLED -> {}
      case CLEARED, EXIT_REACHED -> music.play(Music.RESULTS);
    }
  }

  private static Announcement howToOpenMenuOn(DevicePlatform platform) {
    return switch (platform) {
      case IPHONE -> HOW_TO_OPEN_MENU_ON_IPHONE;
      case ANDROID -> HOW_TO_OPEN_MENU_ON_ANDROID;
      case PC -> HOW_TO_OPEN_MENU_ON_PC;
    };
  }

  private static String nameOf(MainMenuItem item) {
    return switch (item) {
      case TUTORIAL -> "Tutorial";
      case STORY -> "Storymodus";
      case RANDOM -> "Zufallsmodus";
      case ARCADE -> "Arcade-Modus";
      case HIGHSCORE -> "Highscore";
      case OPTIONS -> "Optionen";
    };
  }

  private void fixFront() {
    fixFront(CompassDirection.NORTH);
  }

  private void fixFront(CompassDirection worldFront) {
    front = new HeadingReference(headingSource.currentFacing(), worldFront);
  }

  private Moment roundNow() {
    return roundTime.at(clock.now());
  }

  private Heading currentHeading() {
    return front.headingOf(headingSource.currentFacing());
  }

  private void play(List<SoundCue> cues) {
    cues.stream().filter(this::isWanted).forEach(stage::play);
  }

  private boolean isWanted(SoundCue cue) {
    return options.aimAssist().allows(cue.sound());
  }
}
