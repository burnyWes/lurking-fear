package lurkingfear.game.application;

import java.util.List;
import java.util.Optional;
import lurkingfear.game.domain.Angle;
import lurkingfear.game.domain.Announcement;
import lurkingfear.game.domain.Button;
import lurkingfear.game.domain.Calendar;
import lurkingfear.game.domain.Clock;
import lurkingfear.game.domain.DevicePlatform;
import lurkingfear.game.domain.DialMenu;
import lurkingfear.game.domain.Display;
import lurkingfear.game.domain.Gesture;
import lurkingfear.game.domain.GestureRecognizer;
import lurkingfear.game.domain.GestureThresholds;
import lurkingfear.game.domain.Haptics;
import lurkingfear.game.domain.Heading;
import lurkingfear.game.domain.HeadingReference;
import lurkingfear.game.domain.HeadingSource;
import lurkingfear.game.domain.Highscore;
import lurkingfear.game.domain.HighscoreStore;
import lurkingfear.game.domain.Loadout;
import lurkingfear.game.domain.MainMenuItem;
import lurkingfear.game.domain.MazeGenerator;
import lurkingfear.game.domain.MenuChange;
import lurkingfear.game.domain.Moment;
import lurkingfear.game.domain.Music;
import lurkingfear.game.domain.MusicPlayer;
import lurkingfear.game.domain.PauseMenuItem;
import lurkingfear.game.domain.PlayerStatus;
import lurkingfear.game.domain.RandomSetup;
import lurkingfear.game.domain.RandomSetupStore;
import lurkingfear.game.domain.Randomness;
import lurkingfear.game.domain.RecordScreen;
import lurkingfear.game.domain.Round;
import lurkingfear.game.domain.RoundEnding;
import lurkingfear.game.domain.RoundScreen;
import lurkingfear.game.domain.RoundStatistics;
import lurkingfear.game.domain.RoundTime;
import lurkingfear.game.domain.ScreenSize;
import lurkingfear.game.domain.SettingsStore;
import lurkingfear.game.domain.Sound;
import lurkingfear.game.domain.SoundCue;
import lurkingfear.game.domain.SoundStage;
import lurkingfear.game.domain.Speaker;
import lurkingfear.game.domain.SplashScreen;
import lurkingfear.game.domain.StoryLevel;
import lurkingfear.game.domain.TitleScreen;
import lurkingfear.game.domain.TouchOutcome;
import lurkingfear.game.domain.TouchSample;
import lurkingfear.game.domain.TouchSession;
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
  private static final Announcement MAIN_MENU = new Announcement("Hauptmenü.");
  private static final Announcement GESTURES = new Announcement(SpokenControls.GESTURES);

  private enum Phase {
    AWAITING_MENU,
    AWAITING_NEXT_LEVEL,
    BRIEFING,
    IN_MENU,
    IN_OPTIONS,
    IN_HIGHSCORE,
    IN_RANDOM_MENU,
    AWAITING_RANDOM_MENU,
    IN_ROUND,
    SUSPENDED,
    PAUSED
  }

  private final Speaker speaker;
  private final Display display;
  private final SoundStage stage;
  private final MusicPlayer music;
  private final HeadingSource headingSource;
  private final Clock clock;
  private final Calendar calendar;
  private final HighscoreStore highscores;
  private final Randomness randomness;
  private final Announcement howToOpenMenu;
  private final OptionsScreen options;
  private final HighscoreScreen highscoreScreen;
  private final PauseScreen pauseScreen;
  private final RandomScreen randomScreen;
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
  private Angle pausedFacing = new Angle(0);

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
    this.headingSource = headingSource;
    this.clock = clock;
    this.calendar = calendar;
    this.highscores = highscores;
    this.randomness = randomness;
    this.howToOpenMenu = howToOpenMenuOn(platform);
    this.awaitingInformation = howToOpenMenu;
    this.options =
        new OptionsScreen(speaker, felt, moodMusic, display, settingsStore, clock, platform);
    this.highscoreScreen = new HighscoreScreen(speaker, felt, highscores, display);
    this.pauseScreen = new PauseScreen(speaker, felt, display);
    this.randomScreen = new RandomScreen(speaker, felt, display, randomSetups);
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
      case AWAITING_MENU, AWAITING_NEXT_LEVEL, AWAITING_RANDOM_MENU, BRIEFING -> {}
      case IN_MENU -> mainMenu.turnTo(currentHeading()).ifPresent(this::announce);
      case IN_OPTIONS -> {
        options.turnTo(currentHeading());
        options.playDueSample();
      }
      case IN_HIGHSCORE -> highscoreScreen.turnTo(currentHeading());
      case IN_RANDOM_MENU -> randomScreen.turnTo(currentHeading());
      case IN_ROUND -> advanceRound();
      case SUSPENDED -> {}
      case PAUSED -> pauseScreen.turnTo(currentHeading());
    }
  }

  public void onHidden() {
    if (phase == Phase.IN_ROUND && !round.isOver()) {
      suspendRound();
    }
  }

  public void onVisible() {
    if (phase == Phase.SUSPENDED) {
      openPause();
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
    if (gesture == Gesture.SWIPE_UP) {
      inform();
      return;
    }
    switch (phase) {
      case AWAITING_MENU -> {
        if (gesture.isTap()) {
          openMainMenu();
        }
      }
      case AWAITING_NEXT_LEVEL -> {
        if (gesture.isTap()) {
          nextStoryLevel.ifPresent(
              next -> openBriefing(new PlayedLevel.Story(next), carriedLoadout));
        }
      }
      case AWAITING_RANDOM_MENU -> {
        if (gesture.isTap()) {
          openRandomMenuAfterRound();
        }
      }
      case BRIEFING -> {
        if (gesture.isTap()) {
          speaker.silence();
          startRound(briefedLevel, briefedLoadout);
        }
      }
      case IN_MENU -> {
        if (gesture.isTap()) {
          confirmSelection();
        }
      }
      case IN_OPTIONS -> respondInOptions(gesture);
      case IN_HIGHSCORE -> respondInHighscore(gesture);
      case IN_RANDOM_MENU -> respondInRandomMenu(gesture);
      case IN_ROUND -> respondInRound(gesture);
      case SUSPENDED -> {}
      case PAUSED -> respondInPause(gesture);
    }
  }

  private void respondInOptions(Gesture gesture) {
    if (gesture.isTap() && options.isBackSelected()) {
      returnFromOptions();
    } else {
      options.respondTo(gesture);
    }
  }

  private void returnFromOptions() {
    options.close();
    switch (options.origin()) {
      case MAIN_MENU -> returnToMainMenu();
      case PAUSE -> returnToPause();
    }
  }

  private void respondInHighscore(Gesture gesture) {
    if (gesture.isTap() && highscoreScreen.isBackSelected()) {
      returnToMainMenu();
    } else {
      highscoreScreen.respondTo(gesture);
    }
  }

  private void respondInRandomMenu(Gesture gesture) {
    if (gesture.isTap() && randomScreen.isBackSelected()) {
      returnFromRandomMenu();
    } else if (gesture.isTap() && randomScreen.isStartSelected()) {
      stage.play(SoundCue.atListener(Sound.MENU_OPEN));
      RandomSetup setup = randomScreen.setup();
      openBriefing(
          new PlayedLevel.Random(
              MazeGenerator.generate(setup.size(), setup.rollZombies(randomness), randomness),
              setup),
          Loadout.fresh());
    } else {
      randomScreen.respondTo(gesture);
    }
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
      case SWIPE_DOWN -> {
        play(round.shoot(currentHeading().direction(), roundNow()));
        showRoundIfChanged();
      }
      case SWIPE_RIGHT -> {
        play(round.reload(roundNow()));
        showRoundIfChanged();
      }
      case SWIPE_LEFT -> {
        play(round.switchWeapon(roundNow()));
        showRoundIfChanged();
      }
      case TWO_FINGER_TAP -> pause();
      case SWIPE_UP, TAP_TOP, TAP_BOTTOM -> {}
    }
  }

  private void respondInPause(Gesture gesture) {
    if (gesture == Gesture.TWO_FINGER_TAP) {
      pauseScreen.describeSurroundings(options.directions());
    } else if (gesture.isTap()) {
      pauseScreen
          .selected()
          .ifPresentOrElse(
              this::confirmInPause,
              () -> speaker.say(new Announcement(SpokenMenu.NOTHING_SELECTED)));
    }
  }

  private void pause() {
    suspendRound();
    openPause();
  }

  private void suspendRound() {
    round.stopWalking();
    stage.hum(List.of());
    stage.ambience(List.of());
    roundTime.pause(clock.now());
    music.muffle();
    pausedFacing = currentHeading().direction();
    phase = Phase.SUSPENDED;
  }

  private void openPause() {
    roundFront = front;
    fixFront();
    phase = Phase.PAUSED;
    pauseScreen.open(pausedMap());
  }

  private Optional<PausedMap> pausedMap() {
    return level.hasMap()
        ? Optional.of(new PausedMap(round.exploredMap(), round.playerPosition(), pausedFacing))
        : Optional.empty();
  }

  private void confirmInPause(PauseMenuItem item) {
    switch (item) {
      case CONTINUE -> resumeRound();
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
    front = pauseFront;
    phase = Phase.PAUSED;
    pauseScreen.resumeAt(currentHeading());
  }

  private void resumeRound() {
    stage.play(SoundCue.atListener(Sound.MENU_CLOSE));
    roundTime.resume(clock.now());
    music.unmuffle();
    front = roundFront;
    round.settleAim();
    phase = Phase.IN_ROUND;
    showRound();
    speaker.say(new Announcement(SpokenPause.CONTINUED));
  }

  private void inform() {
    switch (phase) {
      case AWAITING_MENU, AWAITING_NEXT_LEVEL, AWAITING_RANDOM_MENU ->
          speaker.say(awaitingInformation);
      case BRIEFING -> readBriefing();
      case IN_MENU -> speaker.say(describeMainMenu());
      case IN_OPTIONS -> options.describe();
      case IN_HIGHSCORE -> highscoreScreen.describe();
      case IN_RANDOM_MENU -> randomScreen.describe();
      case IN_ROUND -> {
        if (!round.isOver()) {
          speaker.say(describeRound());
        }
      }
      case SUSPENDED -> {}
      case PAUSED -> pauseScreen.describe(roundStatus());
    }
  }

  private Announcement describeMainMenu() {
    return MAIN_MENU.then(
        mainMenu
            .selected()
            .map(item -> new Announcement(nameOf(item) + ".").then(SpokenMenu.HOW_TO_CHOOSE))
            .orElse(new Announcement(SpokenMenu.NOTHING_SELECTED)));
  }

  private Announcement describeRound() {
    Announcement status = roundStatus();
    return level instanceof PlayedLevel.Tutorial ? GESTURES.then(status) : status;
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
    mainMenu.open();
    showMainMenu();
    phase = Phase.IN_MENU;
    music.play(Music.MENU);
    speaker.say(
        MAIN_MENU.then(SpokenMenu.HOW_TO_CHOOSE_AND_REPEAT).then(nameOf(MainMenuItem.front())));
  }

  private void showMainMenu() {
    display.show(mainMenuScreen());
  }

  private TitleScreen mainMenuScreen() {
    return new TitleScreen(mainMenu.selected().map(item -> Button.labeled(nameOf(item))));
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
      case STORY -> openBriefing(new PlayedLevel.Story(StoryLevel.ONE), Loadout.fresh());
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
    front = mainMenuFront;
    mainMenu.resumeAt(currentHeading());
    showMainMenu();
    phase = Phase.IN_MENU;
    speaker.say(
        MAIN_MENU.then(
            mainMenu.selected().map(PlayGame::nameOf).orElse(SpokenMenu.NOTHING_SELECTED)));
  }

  private void openBriefing(PlayedLevel chosen, Loadout loadout) {
    briefedLevel = chosen;
    briefedLoadout = loadout;
    briefing = LevelBriefing.of(chosen, options.mood());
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
    fixFront();
    level = chosen;
    nextStoryLevel = Optional.empty();
    carriedLoadout = Loadout.fresh();
    roundTime = RoundTime.startingAt(clock.now());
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
    boolean wasRunning = !round.isOver();
    List<SoundCue> cues = round.advance(roundNow(), currentHeading().direction());
    stage.placeListener(round.playerPosition());
    play(cues);
    round.emitterPositions().forEach(stage::follow);
    stage.hum(round.wallHums());
    stage.ambience(round.ambience());
    showRoundIfChanged();
    if (wasRunning) {
      round.ending().ifPresent(this::playMusicFor);
    }
    if (round.statisticsDue(roundNow())) {
      RoundStatistics statistics = round.statistics();
      awaitingInformation =
          SpokenStatistics.of(statistics, isNewHighscore(statistics), options.mood(), level);
      display.show(
          new RecordScreen(
              ShownResult.headingOf(statistics.ending(), level),
              ShownRecord.rowsOf(statistics, options.mood(), level)));
      speaker.say(awaitingInformation);
      playResultMusicAfter(statistics.ending());
      nextStoryLevel = storyLevelAfter(statistics.ending());
      if (nextStoryLevel.isPresent()) {
        carriedLoadout = round.loadout(roundNow());
        phase = Phase.AWAITING_NEXT_LEVEL;
      } else if (level instanceof PlayedLevel.Random) {
        phase = Phase.AWAITING_RANDOM_MENU;
      } else {
        phase = Phase.AWAITING_MENU;
      }
    }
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
    front = new HeadingReference(headingSource.currentFacing());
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
