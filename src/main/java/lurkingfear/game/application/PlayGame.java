package lurkingfear.game.application;

import java.util.List;
import java.util.Optional;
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
import lurkingfear.game.domain.Level;
import lurkingfear.game.domain.Loadout;
import lurkingfear.game.domain.MainMenuItem;
import lurkingfear.game.domain.MenuChange;
import lurkingfear.game.domain.Moment;
import lurkingfear.game.domain.Mood;
import lurkingfear.game.domain.Music;
import lurkingfear.game.domain.MusicPlayer;
import lurkingfear.game.domain.PauseMenuItem;
import lurkingfear.game.domain.PlayerStatus;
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
import lurkingfear.game.domain.TouchSample;
import lurkingfear.game.domain.TouchTrace;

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
  private static final Announcement GESTURES =
      Announcement.of(
          "Nach unten wischen schießt,",
          "nach rechts wischen lädt nach,",
          "nach links wischen wechselt die Waffe,",
          "nach oben wischen sagt den Status an,",
          "unten tippen pausiert.");
  private static final Announcement ARCADE_STARTED = new Announcement("Arcade-Modus");
  private static final Announcement STORY_STARTED =
      Announcement.of(
          "Storymodus, Level 1.",
          "Finde den Ausgang, er pingt alle drei Sekunden.",
          "Halte den oberen Rand gedrückt, um in Blickrichtung zu laufen.");
  private static final Announcement LEVEL_TWO_STARTED =
      Announcement.of(
          "Level 2.",
          "Finde den Ausgang.",
          "Waffen und Gesundheit hast du aus Level 1 mitgenommen.");
  private static final Announcement HOW_TO_WALK =
      new Announcement("Oberen Rand gedrückt halten läuft,");

  private enum Phase {
    AWAITING_MENU,
    AWAITING_NEXT_LEVEL,
    IN_MENU,
    IN_OPTIONS,
    IN_HIGHSCORE,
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
  private final GestureRecognizer recognizer = new GestureRecognizer(GestureThresholds.standard());
  private final DialMenu<MainMenuItem> mainMenu =
      new DialMenu<>(MainMenuItem.fromLeftToRight(), MainMenuItem.front());
  private Phase phase = Phase.AWAITING_MENU;
  private Round round;
  private RoundTime roundTime;
  private HeadingReference roundFront;
  private Level level;
  private Optional<StoryLevel> storyLevel = Optional.empty();
  private Optional<StoryLevel> nextStoryLevel = Optional.empty();
  private Loadout carriedLoadout = Loadout.fresh();
  private HeadingReference front;
  private HeadingReference mainMenuFront;
  private HeadingReference pauseFront;
  private Announcement awaitingInformation;
  private Optional<PlayerStatus> shownStatus = Optional.empty();
  private boolean walkingTouch;

  public PlayGame(
      Speaker speaker,
      SoundStage stage,
      Haptics haptics,
      Display display,
      MusicPlayer music,
      SettingsStore settingsStore,
      HighscoreStore highscores,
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
  }

  public void begin() {
    options.restoreSettings();
    awaitingInformation = howToOpenMenu;
    display.show(new SplashScreen());
    speaker.say(awaitingInformation);
  }

  public void onFrame() {
    switch (phase) {
      case AWAITING_MENU, AWAITING_NEXT_LEVEL -> {}
      case IN_MENU -> mainMenu.turnTo(currentHeading()).ifPresent(this::announce);
      case IN_OPTIONS -> {
        options.turnTo(currentHeading());
        options.playDueSample();
      }
      case IN_HIGHSCORE -> highscoreScreen.turnTo(currentHeading());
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

  public void onPress(TouchSample sample, ScreenSize screen) {
    if (phase == Phase.IN_ROUND && round.allowsWalking() && screen.isInTopQuarter(sample)) {
      round.startWalking(roundNow());
      walkingTouch = true;
    }
  }

  public void onRelease() {
    if (walkingTouch) {
      walkingTouch = false;
      round.stopWalking();
    }
  }

  public void onTouch(TouchTrace trace, ScreenSize screen) {
    if (walkingTouch) {
      return;
    }
    recognizer.recognize(trace, screen).ifPresent(this::respondTo);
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
          nextStoryLevel.ifPresent(next -> startStory(next, carriedLoadout));
        }
      }
      case IN_MENU -> {
        if (gesture.isTap()) {
          confirmSelection();
        }
      }
      case IN_OPTIONS -> respondInOptions(gesture);
      case IN_HIGHSCORE -> respondInHighscore(gesture);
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
      case TAP_BOTTOM -> pause();
      case SWIPE_UP, TAP_TOP -> {}
    }
  }

  private void respondInPause(Gesture gesture) {
    if (gesture.isTap()) {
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
    phase = Phase.SUSPENDED;
  }

  private void openPause() {
    roundFront = front;
    fixFront();
    phase = Phase.PAUSED;
    pauseScreen.open();
  }

  private void confirmInPause(PauseMenuItem item) {
    switch (item) {
      case CONTINUE -> resumeRound();
      case OPTIONS -> openOptionsFromPause();
      case MAIN_MENU -> {
        stage.play(SoundCue.atListener(Sound.MENU_CONFIRM));
        music.unmuffle();
        openMainMenu();
      }
    }
  }

  private void openOptionsFromPause() {
    stage.play(SoundCue.atListener(Sound.MENU_CONFIRM));
    pauseFront = front;
    fixFront();
    phase = Phase.IN_OPTIONS;
    options.open(OptionsOrigin.PAUSE);
  }

  private void returnToPause() {
    stage.play(SoundCue.atListener(Sound.MENU_CONFIRM));
    front = pauseFront;
    phase = Phase.PAUSED;
    pauseScreen.resumeAt(currentHeading());
  }

  private void resumeRound() {
    stage.play(SoundCue.atListener(Sound.MENU_CONFIRM));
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
      case AWAITING_MENU, AWAITING_NEXT_LEVEL -> speaker.say(awaitingInformation);
      case IN_MENU -> speaker.say(describeMainMenu());
      case IN_OPTIONS -> options.describe();
      case IN_HIGHSCORE -> highscoreScreen.describe();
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
    return switch (level) {
      case TUTORIAL -> GESTURES.then(status);
      case STORY -> HOW_TO_WALK.then(GESTURES).then(status);
      case ARCADE -> status;
    };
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
    stage.play(SoundCue.atListener(Sound.MENU_CONFIRM));
    switch (item) {
      case TUTORIAL -> startRound(Level.TUTORIAL);
      case STORY -> startStory(StoryLevel.ONE, Loadout.fresh());
      case ARCADE -> startRound(Level.ARCADE);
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
    stage.play(SoundCue.atListener(Sound.MENU_CONFIRM));
    front = mainMenuFront;
    mainMenu.resumeAt(currentHeading());
    showMainMenu();
    phase = Phase.IN_MENU;
    speaker.say(
        MAIN_MENU.then(
            mainMenu.selected().map(PlayGame::nameOf).orElse(SpokenMenu.NOTHING_SELECTED)));
  }

  private void startStory(StoryLevel chosen, Loadout loadout) {
    startRound(Level.STORY, Optional.of(chosen), loadout);
  }

  private void startRound(Level chosen) {
    startRound(chosen, Optional.empty(), Loadout.fresh());
  }

  private void startRound(Level chosen, Optional<StoryLevel> chosenStoryLevel, Loadout loadout) {
    fixFront();
    level = chosen;
    storyLevel = chosenStoryLevel;
    nextStoryLevel = Optional.empty();
    carriedLoadout = Loadout.fresh();
    roundTime = RoundTime.startingAt(clock.now());
    round =
        switch (chosen) {
          case TUTORIAL -> Round.tutorial(roundNow(), randomness);
          case STORY ->
              Round.story(chosenStoryLevel.orElseThrow(), roundNow(), randomness, loadout);
          case ARCADE -> Round.arcade(roundNow(), randomness);
        };
    phase = Phase.IN_ROUND;
    showRound();
    music.play(musicOf(chosen));
    stage.placeListener(round.playerPosition());
    stage.face(currentHeading());
    speaker.say(introductionTo(chosen));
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
          SpokenStatistics.of(statistics, isNewHighscore(statistics), options.mood(), storyLevel);
      display.show(
          new RecordScreen(
              ShownResult.headingOf(statistics.ending()),
              ShownRecord.rowsOf(statistics, options.mood())));
      speaker.say(awaitingInformation);
      nextStoryLevel = storyLevelAfter(statistics.ending());
      if (nextStoryLevel.isPresent()) {
        carriedLoadout = round.loadout(roundNow());
        phase = Phase.AWAITING_NEXT_LEVEL;
      } else {
        phase = Phase.AWAITING_MENU;
      }
    }
  }

  private Optional<StoryLevel> storyLevelAfter(RoundEnding ending) {
    if (ending != RoundEnding.EXIT_REACHED) {
      return Optional.empty();
    }
    return storyLevel.flatMap(StoryLevel::next);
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
    if (level != Level.ARCADE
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

  private static Announcement howToOpenMenuOn(DevicePlatform platform) {
    return switch (platform) {
      case IPHONE -> HOW_TO_OPEN_MENU_ON_IPHONE;
      case ANDROID -> HOW_TO_OPEN_MENU_ON_ANDROID;
    };
  }

  private static Music musicOf(Level level) {
    return switch (level) {
      case TUTORIAL -> Music.TUTORIAL;
      case STORY, ARCADE -> Music.ARCADE;
    };
  }

  private Announcement introductionTo(Level level) {
    return switch (level) {
      case TUTORIAL -> new Announcement(firstEnemyFor(options.mood())).then(GESTURES);
      case STORY -> introductionTo(storyLevel.orElseThrow());
      case ARCADE -> ARCADE_STARTED;
    };
  }

  private static Announcement introductionTo(StoryLevel chosen) {
    return switch (chosen) {
      case ONE -> STORY_STARTED;
      case TWO -> LEVEL_TWO_STARTED;
    };
  }

  private static String firstEnemyFor(Mood mood) {
    return switch (mood) {
      case SCARY -> "Vor dir steht ein Zombie.";
      case CUTE -> "Vor dir steht ein Einhorn.";
    };
  }

  private static String nameOf(MainMenuItem item) {
    return switch (item) {
      case TUTORIAL -> "Tutorial";
      case STORY -> "Storymodus";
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
