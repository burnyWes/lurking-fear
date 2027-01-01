package lurkingfear.game.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import lurkingfear.game.domain.AimAssistLevel;
import lurkingfear.game.domain.AimAssistSetting;
import lurkingfear.game.domain.AmbientSound;
import lurkingfear.game.domain.Angle;
import lurkingfear.game.domain.Arena;
import lurkingfear.game.domain.AudioChannel;
import lurkingfear.game.domain.AudioSettings;
import lurkingfear.game.domain.BriefingScreen;
import lurkingfear.game.domain.Button;
import lurkingfear.game.domain.ButtonSlot;
import lurkingfear.game.domain.CalendarDate;
import lurkingfear.game.domain.ColorScheme;
import lurkingfear.game.domain.DevicePlatform;
import lurkingfear.game.domain.DirectionStyle;
import lurkingfear.game.domain.EnemyKind;
import lurkingfear.game.domain.FixedRandomness;
import lurkingfear.game.domain.Flash;
import lurkingfear.game.domain.GameSettings;
import lurkingfear.game.domain.Highscore;
import lurkingfear.game.domain.Kills;
import lurkingfear.game.domain.MapPicture;
import lurkingfear.game.domain.MapScreen;
import lurkingfear.game.domain.MapView;
import lurkingfear.game.domain.MenuEdges;
import lurkingfear.game.domain.MenuScreen;
import lurkingfear.game.domain.Milliseconds;
import lurkingfear.game.domain.Mood;
import lurkingfear.game.domain.NoticeScreen;
import lurkingfear.game.domain.PlayerHealth;
import lurkingfear.game.domain.PlayerStatus;
import lurkingfear.game.domain.Position;
import lurkingfear.game.domain.RecordRow;
import lurkingfear.game.domain.RecordScreen;
import lurkingfear.game.domain.RoundEnding;
import lurkingfear.game.domain.RoundScreen;
import lurkingfear.game.domain.RoundStatistics;
import lurkingfear.game.domain.SafeView;
import lurkingfear.game.domain.ScreenArea;
import lurkingfear.game.domain.ScreenSize;
import lurkingfear.game.domain.Sound;
import lurkingfear.game.domain.SoundCue;
import lurkingfear.game.domain.SpeechRate;
import lurkingfear.game.domain.SplashScreen;
import lurkingfear.game.domain.StoryLevel;
import lurkingfear.game.domain.Tile;
import lurkingfear.game.domain.TitleScreen;
import lurkingfear.game.domain.TouchSample;
import lurkingfear.game.domain.TouchTrace;
import lurkingfear.game.domain.Turn;
import lurkingfear.game.domain.Vibration;
import lurkingfear.game.domain.Volume;
import lurkingfear.game.domain.WeaponKind;
import lurkingfear.game.domain.WeaponStatus;
import lurkingfear.game.domain.WindowGlow;
import org.junit.jupiter.api.Test;

class PlayGameTest {

  private static final MenuEdges BOTH_SIDES = new MenuEdges(true, true);
  private static final MenuEdges ONLY_LEFT = new MenuEdges(true, false);
  private static final MenuEdges ONLY_RIGHT = new MenuEdges(false, true);

  private static final ScreenSize SCREEN = new ScreenSize(400, 800);
  private static final ScreenSize SCREEN_WITH_MAP =
      new ScreenSize(400, 800, Optional.of(new ScreenArea(16, 120, 368, 480)));
  private static final Position ZOMBIE_SPOT = new Position(1.5, 2.5);
  private static final double FRONT = 40;
  private static final AimAssistSetting AIM_ASSIST_CRITICAL =
      new AimAssistSetting(true, AimAssistLevel.CRITICAL);
  private static final AimAssistSetting AIM_ASSIST_HIT =
      new AimAssistSetting(true, AimAssistLevel.HIT);
  private static final AimAssistSetting AIM_ASSIST_HIT_AND_CRITICAL =
      new AimAssistSetting(true, AimAssistLevel.HIT_AND_CRITICAL);
  private static final long FLIGHT_TIME = 100;
  private static final long[] TUTORIAL_FLIGHT_TIMES = {100, 250, 500, 750, 950};
  private static final Position ARCADE_SPAWN = new Position(10, 19.5);
  private static final long ARCADE_FLIGHT_TIME = 475;
  private static final long ARCADE_FRAME = 100;
  private static final int MOST_ARCADE_FRAMES = 1200;
  private static final long BEFORE_THE_PAUSE = 2000;
  private static final long FIRST_ZOMBIE_BITE = 18_000;
  private static final String MENU_OPENED =
      "Hauptmenü. Dreh dich, um zu wählen, tippe zum Bestätigen, nach oben wischen wiederholt."
          + " Storymodus";
  private static final String GESTURES =
      "Nach unten wischen schießt, nach rechts wischen lädt nach, nach links wischen wechselt"
          + " die Waffe, nach oben wischen sagt den Status an, mit zwei Fingern tippen pausiert.";
  private static final String PAUSED =
      "Pause. Dreh dich, um zu wählen, tippe zum Bestätigen, nach oben wischen wiederholt."
          + " Weiter.";
  private static final String PAUSED_WITH_MAP =
      "Pause. Dreh dich, um zu wählen, tippe zum Bestätigen, nach oben wischen wiederholt,"
          + " mit zwei Fingern tippen beschreibt die Umgebung. Weiter.";
  private static final String HOW_TO_OPEN_MENU =
      "VoiceOver jetzt mit Dreifachklick ausschalten. Halte das iPhone vor dich und tippe,"
          + " um das Hauptmenü zu öffnen.";
  private static final CalendarDate TODAY = new CalendarDate(23, 12, 2026);
  private static final RoundStatistics ARCADE_DEATH_WITHOUT_KILLS =
      new RoundStatistics(
          RoundEnding.PLAYER_KILLED,
          Kills.none().plus(EnemyKind.ZOMBIE, 0),
          new Milliseconds(34_000),
          0,
          0,
          0);
  private static final Highscore RECORD =
      new Highscore(
          new RoundStatistics(
              RoundEnding.PLAYER_KILLED,
              Kills.none().plus(EnemyKind.ZOMBIE, 23),
              new Milliseconds(252_000),
              80,
              60,
              9),
          TODAY);
  private static final String RECORD_READ =
      "23 Zombies in 4 Minuten 12. 80 Schüsse, 60 Treffer, davon 9 Kopfschüsse. Erzielt am 23."
          + " Dezember 2026.";
  private static final String HOW_TO_CHANGE_MOOD =
      "Tippe zum Umschalten. Wische nach links für niedlich, nach rechts für gruselig.";
  private static final String HOW_TO_CHANGE_COLORS =
      "Tippe zum Umschalten. Wische nach links für invertiert, nach rechts für normal.";
  private static final String HOW_TO_RETURN = "Dreh dich nach links und tippe, um zurückzukehren.";
  private static final String HOW_TO_OPEN_MENU_ON_ANDROID =
      "TalkBack jetzt ausschalten, dazu beide Lautstärketasten drei Sekunden gedrückt halten."
          + " Halte das Handy vor dich und tippe, um das Hauptmenü zu öffnen.";

  private final RecordingSpeaker speaker = new RecordingSpeaker();
  private final RecordingSoundStage stage = new RecordingSoundStage();
  private final RecordingHaptics haptics = new RecordingHaptics();
  private final RecordingDisplay display = new RecordingDisplay();
  private final RecordingMusicPlayer music = new RecordingMusicPlayer();
  private final InMemorySettingsStore settings = new InMemorySettingsStore();
  private final InMemoryHighscoreStore highscores = new InMemoryHighscoreStore();
  private final InMemoryRandomSetupStore randomSetups = new InMemoryRandomSetupStore();
  private final FakeHeadingSource heading = new FakeHeadingSource();
  private final SteppingClock clock = new SteppingClock();
  private final PlayGame game = gameOn(DevicePlatform.IPHONE);

  @Test
  void explains_how_to_open_the_main_menu() {
    game.begin();

    assertThat(speaker.lastSpoken()).isEqualTo(HOW_TO_OPEN_MENU);
  }

  @Test
  void explains_on_android_how_to_turn_off_talkback() {
    PlayGame android = gameOn(DevicePlatform.ANDROID);

    android.begin();
    touch(android, swipeUp());

    assertThat(speaker.spoken())
        .containsExactly(HOW_TO_OPEN_MENU_ON_ANDROID, HOW_TO_OPEN_MENU_ON_ANDROID);
  }

  private PlayGame gameOn(DevicePlatform platform) {
    return new PlayGame(
        speaker,
        stage,
        haptics,
        display,
        music,
        settings,
        highscores,
        randomSetups,
        heading,
        clock,
        new FixedCalendar(TODAY),
        new FixedRandomness(0),
        platform);
  }

  @Test
  void stays_silent_until_the_first_tap() {
    game.begin();
    game.onFrame();
    touch(game, swipeDown());

    assertThat(stage.takePlayed()).isEmpty();
  }

  @Test
  void the_first_tap_opens_the_main_menu_with_the_story_mode_selected() {
    openMenu();

    assertThat(speaker.lastSpoken()).isEqualTo(MENU_OPENED);
    assertThat(stage.listener()).isNull();
    assertThat(stage.takePlayed()).isEmpty();
  }

  @Test
  void turning_right_selects_random_then_arcade_and_left_the_tutorial() {
    openMenu();

    heading.turnTo(FRONT + 60);
    game.onFrame();
    assertThat(speaker.lastSpoken()).isEqualTo("Arcade-Modus");

    heading.turnTo(FRONT + 30);
    game.onFrame();
    assertThat(speaker.lastSpoken()).isEqualTo("Zufallsmodus");

    heading.turnTo(FRONT);
    game.onFrame();
    assertThat(speaker.lastSpoken()).isEqualTo("Storymodus");

    heading.turnTo(FRONT - 30);
    game.onFrame();
    assertThat(speaker.lastSpoken()).isEqualTo("Tutorial");
  }

  @Test
  void a_change_of_selection_plays_the_select_sound_at_the_listener() {
    openMenu();

    heading.turnTo(FRONT + 30);
    game.onFrame();

    assertThat(stage.takePlayed()).containsExactly(SoundCue.atListener(Sound.MENU_SELECT));
  }

  @Test
  void leaving_the_menu_plays_the_unselect_sound_without_announcement() {
    openMenu();
    int spokenBefore = speaker.spoken().size();

    heading.turnTo(FRONT - 70);
    game.onFrame();

    assertThat(stage.takePlayed()).containsExactly(SoundCue.atListener(Sound.MENU_UNSELECT));
    assertThat(speaker.spoken()).hasSize(spokenBefore);
  }

  @Test
  void an_unchanged_selection_is_not_announced_again() {
    openMenu();
    int spokenBefore = speaker.spoken().size();

    heading.turnTo(FRONT + 10);
    game.onFrame();
    game.onFrame();

    assertThat(speaker.spoken()).hasSize(spokenBefore);
  }

  @Test
  void a_tap_on_the_tutorial_confirms_and_starts_the_round() {
    openMenuWithTheTutorialAhead();
    stage.takePlayed();

    touch(game, tap());
    touch(game, tap());

    assertThat(stage.takePlayed())
        .containsExactly(
            SoundCue.atListener(Sound.MENU_OPEN),
            SoundCue.at(Sound.ZOMBIE_MOAN_1, ZOMBIE_SPOT),
            SoundCue.at(Sound.ZOMBIE_SHUFFLE_1, ZOMBIE_SPOT));
  }

  @Test
  void the_stage_follows_the_zombie_from_frame_to_frame() {
    startArcade();

    clock.advance(1000);
    game.onFrame();

    assertThat(stage.followed().values()).containsExactly(new Position(10, 19));
  }

  @Test
  void a_tap_on_arcade_starts_the_arcade_round_straight_ahead() {
    openMenu();
    heading.turnTo(FRONT + 60);
    game.onFrame();
    stage.takePlayed();
    int spokenBefore = speaker.spoken().size();

    touch(game, tap());
    touch(game, tap());

    assertThat(speaker.spoken()).hasSize(spokenBefore + 1);
    assertThat(speaker.lastSpoken())
        .isEqualTo(
            LevelBriefing.of(new PlayedLevel.Arcade(), Mood.SCARY, ControlScheme.TOUCH)
                .spoken()
                .text());
    assertThat(stage.listener()).isEqualTo(new Position(10, 10));
    assertThat(stage.takePlayed())
        .containsExactly(
            SoundCue.atListener(Sound.MENU_OPEN),
            SoundCue.at(Sound.ZOMBIE_MOAN_1, ARCADE_SPAWN),
            SoundCue.at(Sound.ZOMBIE_SHUFFLE_1, ARCADE_SPAWN));
  }

  @Test
  void the_arcade_round_fixes_straight_ahead_anew() {
    openMenu();
    heading.turnTo(FRONT + 60);
    game.onFrame();
    touch(game, tap());
    touch(game, tap());
    touch(game, swipeDown());
    stage.takePlayed();

    clock.advance(ARCADE_FLIGHT_TIME - 1);
    game.onFrame();
    assertThat(stage.takePlayed()).extracting(SoundCue::sound).doesNotContain(Sound.HEADSHOT);

    clock.advance(1);
    game.onFrame();
    assertThat(stage.takePlayed()).extracting(SoundCue::sound).contains(Sound.HEADSHOT);
  }

  @Test
  void a_tap_on_the_tutorial_opens_its_briefing_without_starting_the_round() {
    openTutorialBriefing();
    stage.takePlayed();
    clock.advance(5000);
    game.onFrame();

    LevelBriefing briefing =
        LevelBriefing.of(new PlayedLevel.Tutorial(), Mood.SCARY, ControlScheme.TOUCH);
    assertThat(display.lastScreen()).isEqualTo(briefing.shownAt(SpeechRate.NORMAL));
    assertThat(speaker.lastSpoken()).isEqualTo(briefing.spoken().text());
    assertThat(display.screens()).noneMatch(RoundScreen.class::isInstance);
    assertThat(stage.listener()).isNull();
    assertThat(stage.takePlayed()).isEmpty();
  }

  @Test
  void a_new_game_in_the_story_mode_opens_the_briefing_of_level_one() {
    openMenu();
    touch(game, tap());
    touch(game, tap());

    LevelBriefing briefing =
        LevelBriefing.of(
            new PlayedLevel.Story(StoryLevel.ONE, StoryArrival.NEW_GAME),
            Mood.SCARY,
            ControlScheme.TOUCH);
    assertThat(display.lastScreen()).isEqualTo(briefing.shownAt(SpeechRate.NORMAL));
    assertThat(speaker.phrasesOfLastSpoken()).isEqualTo(briefing.spoken().phrases());
    assertThat(stage.listener()).isNull();
  }

  @Test
  void a_tap_on_the_arcade_mode_opens_the_arcade_briefing() {
    openMenu();
    heading.turnTo(FRONT + 60);
    game.onFrame();
    touch(game, tap());

    LevelBriefing briefing =
        LevelBriefing.of(new PlayedLevel.Arcade(), Mood.SCARY, ControlScheme.TOUCH);
    assertThat(display.lastScreen()).isEqualTo(briefing.shownAt(SpeechRate.NORMAL));
    assertThat(speaker.lastSpoken()).isEqualTo(briefing.spoken().text());
    assertThat(display.screens()).noneMatch(RoundScreen.class::isInstance);
  }

  @Test
  void a_tap_on_the_briefing_silences_the_story_and_starts_the_round() {
    openTutorialBriefing();
    int spokenBefore = speaker.spoken().size();

    touch(game, tapTop());

    assertThat(speaker.silenceCount()).isEqualTo(1);
    assertThat(display.lastScreen()).isInstanceOf(RoundScreen.class);
    assertThat(speaker.spoken()).hasSize(spokenBefore);
    assertThat(stage.listener()).isNotNull();
  }

  @Test
  void a_tap_on_the_bottom_of_the_briefing_starts_the_round_without_pausing() {
    openTutorialBriefing();

    touch(game, tap());
    game.onFrame();

    assertThat(display.lastScreen()).isInstanceOf(RoundScreen.class);
    assertThat(display.screens()).noneMatch(MenuScreen.class::isInstance);
  }

  @Test
  void a_swipe_up_on_the_briefing_shows_and_reads_it_again() {
    openTutorialBriefing();
    LevelBriefing briefing =
        LevelBriefing.of(new PlayedLevel.Tutorial(), Mood.SCARY, ControlScheme.TOUCH);
    int shownBefore = display.screens().size();

    touch(game, swipeUp());

    assertThat(display.screens()).hasSize(shownBefore + 1);
    assertThat(display.lastScreen()).isEqualTo(briefing.shownAt(SpeechRate.NORMAL));
    assertThat(speaker.spoken().subList(speaker.spoken().size() - 2, speaker.spoken().size()))
        .containsExactly(briefing.spoken().text(), briefing.spoken().text());
  }

  @Test
  void other_swipes_on_the_briefing_do_nothing() {
    openTutorialBriefing();
    List<String> spokenBefore = speaker.spoken();
    int shownBefore = display.screens().size();
    stage.takePlayed();

    touch(game, swipeDown());
    touch(game, swipeLeft());
    touch(game, swipeRight());

    assertThat(speaker.spoken()).isEqualTo(spokenBefore);
    assertThat(display.screens()).hasSize(shownBefore);
    assertThat(stage.takePlayed()).isEmpty();
    assertThat(speaker.silenceCount()).isZero();
  }

  @Test
  void the_round_starts_without_an_introduction_and_a_swipe_up_still_explains_it() {
    startRound();
    String spokenAtStart = speaker.lastSpoken();

    touch(game, swipeUp());

    assertThat(spokenAtStart)
        .isEqualTo(
            LevelBriefing.of(new PlayedLevel.Tutorial(), Mood.SCARY, ControlScheme.TOUCH)
                .spoken()
                .text());
    assertThat(speaker.lastSpoken()).startsWith(GESTURES);
  }

  @Test
  void the_front_is_fixed_by_the_tap_on_the_briefing() {
    openTutorialBriefing();
    heading.turnTo(FRONT + 50);
    touch(game, tap());
    stage.takePlayed();

    shootAndLetTheBulletLand(TUTORIAL_FLIGHT_TIMES[0]);

    assertThat(stage.takePlayed()).extracting(SoundCue::sound).contains(Sound.ZOMBIE_DEATH);
  }

  @Test
  void the_briefing_scrolls_at_the_chosen_speech_rate() {
    settings.save(GameSettings.defaults().withAudio(AudioSettings.defaults().faster()));

    openTutorialBriefing();

    assertThat(display.lastScreen())
        .isEqualTo(
            LevelBriefing.of(new PlayedLevel.Tutorial(), Mood.SCARY, ControlScheme.TOUCH)
                .shownAt(new SpeechRate(110)));
  }

  @Test
  void the_cute_briefing_tells_the_cute_story() {
    settings.save(GameSettings.defaults().withMood(Mood.CUTE));

    openTutorialBriefing();

    LevelBriefing briefing =
        LevelBriefing.of(new PlayedLevel.Tutorial(), Mood.CUTE, ControlScheme.TOUCH);
    assertThat(display.lastScreen()).isEqualTo(briefing.shownAt(SpeechRate.NORMAL));
    assertThat(speaker.lastSpoken()).isEqualTo(briefing.spoken().text());
  }

  @Test
  void the_main_menu_lists_each_way_to_choose_as_a_separate_phrase() {
    openMenu();

    assertThat(speaker.phrasesOfLastSpoken())
        .containsExactly(
            "Hauptmenü.",
            "Dreh dich, um zu wählen,",
            "tippe zum Bestätigen,",
            "nach oben wischen wiederholt.",
            "Storymodus");
  }

  @Test
  void a_tap_without_selection_asks_to_turn_back() {
    openMenu();
    heading.turnTo(FRONT - 70);
    game.onFrame();
    stage.takePlayed();

    touch(game, tap());

    assertThat(speaker.lastSpoken())
        .isEqualTo("Kein Menüpunkt ausgewählt. Dreh dich zurück nach vorne.");
    assertThat(stage.takePlayed()).isEmpty();
    assertThat(stage.listener()).isNull();
  }

  @Test
  void swipes_in_the_menu_stay_silent() {
    openMenu();
    int spokenBefore = speaker.spoken().size();

    touch(game, swipeDown());
    touch(game, swipeRight());
    touch(game, swipeLeft());

    assertThat(speaker.spoken()).hasSize(spokenBefore);
    assertThat(stage.takePlayed()).isEmpty();
  }

  @Test
  void starting_the_round_places_the_player_and_lets_the_zombie_be_heard() {
    openMenuWithTheTutorialAhead();
    stage.takePlayed();
    touch(game, tap());
    touch(game, tap());

    assertThat(stage.listener()).isEqualTo(new Position(1.5, 0.5));
    assertThat(stage.takePlayed())
        .containsExactly(
            SoundCue.atListener(Sound.MENU_OPEN),
            SoundCue.at(Sound.ZOMBIE_MOAN_1, ZOMBIE_SPOT),
            SoundCue.at(Sound.ZOMBIE_SHUFFLE_1, ZOMBIE_SPOT));
    assertThat(speaker.lastSpoken()).contains("Zombie");
  }

  @Test
  void a_swipe_down_is_heard_only_as_the_shot() {
    startRound();
    stage.takePlayed();

    touch(game, swipeDown());

    assertThat(stage.takePlayed()).containsExactly(SoundCue.atListener(Sound.PISTOL_SHOT));
  }

  @Test
  void starting_the_round_fixes_straight_ahead() {
    startRound();
    touch(game, swipeDown());
    stage.takePlayed();

    clock.advance(FLIGHT_TIME);
    game.onFrame();

    assertThat(stage.takePlayed()).extracting(SoundCue::sound).contains(Sound.HEADSHOT);
  }

  @Test
  void turning_away_makes_the_shot_miss_and_hit_the_wall() {
    startRound();
    stage.takePlayed();
    heading.turnTo(FRONT + 30);
    touch(game, swipeDown());
    stage.takePlayed();

    clock.advance(FLIGHT_TIME);
    game.onFrame();
    assertThat(stage.takePlayed()).isEmpty();

    clock.advance(51);
    game.onFrame();
    assertThat(stage.takePlayed()).extracting(SoundCue::sound).containsExactly(Sound.WALL_IMPACT);
  }

  @Test
  void turning_onto_the_tutorial_zombie_sounds_the_aim_assist() {
    settings.save(GameSettings.defaults().withAimAssist(AIM_ASSIST_CRITICAL));
    startRound();
    heading.turnTo(FRONT + 30);
    game.onFrame();
    stage.takePlayed();

    heading.turnTo(FRONT);
    game.onFrame();

    assertThat(stage.takePlayed()).contains(SoundCue.atListener(Sound.AIM_CRITICAL_ON));
  }

  @Test
  void continuing_from_the_pause_sounds_no_aim_assist() {
    settings.save(GameSettings.defaults().withAimAssist(AIM_ASSIST_CRITICAL));
    startRound();
    heading.turnTo(FRONT + 30);
    game.onFrame();
    twoFingerTap(game);
    heading.turnTo(FRONT + 30);
    touch(game, tapTop());
    stage.takePlayed();

    heading.turnTo(FRONT);
    game.onFrame();
    game.onFrame();

    assertThat(stage.takePlayed()).extracting(SoundCue::sound).noneMatch(Sound::isAimAssist);
  }

  @Test
  void the_aim_assist_stays_unheard_by_default() {
    startRound();
    heading.turnTo(FRONT + 30);
    game.onFrame();
    heading.turnTo(FRONT);
    game.onFrame();

    assertThat(stage.takePlayed()).extracting(SoundCue::sound).noneMatch(Sound::isAimAssist);
  }

  @Test
  void the_hit_level_sounds_on_the_body_but_not_on_the_head() {
    settings.save(GameSettings.defaults().withAimAssist(AIM_ASSIST_HIT));
    startRound();
    heading.turnTo(FRONT + 30);
    game.onFrame();
    stage.takePlayed();

    heading.turnTo(FRONT + 5);
    game.onFrame();
    assertThat(stage.takePlayed()).containsExactly(SoundCue.atListener(Sound.AIM_HIT_ON));

    heading.turnTo(FRONT);
    game.onFrame();
    assertThat(stage.takePlayed()).extracting(SoundCue::sound).noneMatch(Sound::isAimAssist);
  }

  @Test
  void the_critical_level_sounds_no_hit_window() {
    settings.save(GameSettings.defaults().withAimAssist(AIM_ASSIST_CRITICAL));
    startRound();
    heading.turnTo(FRONT + 30);
    game.onFrame();
    stage.takePlayed();

    heading.turnTo(FRONT);
    game.onFrame();

    assertThat(stage.takePlayed())
        .extracting(SoundCue::sound)
        .contains(Sound.AIM_CRITICAL_ON)
        .doesNotContain(Sound.AIM_HIT_ON, Sound.AIM_HIT_OFF);
  }

  @Test
  void the_aim_assist_switched_on_in_the_options_is_heard_in_the_round() {
    openOptions();
    turnToOption(150);
    touch(game, tap());
    turnToOption(0);
    touch(game, tap());
    heading.turnTo(FRONT - 30);
    game.onFrame();
    touch(game, tap());
    touch(game, tap());
    heading.turnTo(FRONT);
    game.onFrame();
    stage.takePlayed();

    heading.turnTo(FRONT - 30);
    game.onFrame();

    assertThat(stage.takePlayed()).contains(SoundCue.atListener(Sound.AIM_CRITICAL_ON));
  }

  @Test
  void each_frame_turns_the_listener_with_the_player() {
    startRound();
    heading.turnTo(FRONT + 30);

    game.onFrame();

    assertThat(stage.heading().direction().degrees()).isEqualTo(30);
  }

  @Test
  void frames_keep_the_zombie_audible() {
    startRound();
    stage.takePlayed();
    clock.advance(800);

    game.onFrame();

    assertThat(stage.takePlayed())
        .containsExactly(SoundCue.at(Sound.ZOMBIE_SHUFFLE_2, ZOMBIE_SPOT));
  }

  @Test
  void swipe_right_reloads() {
    startRound();
    touch(game, swipeDown());
    stage.takePlayed();

    touch(game, swipeRight());

    assertThat(stage.takePlayed()).containsExactly(SoundCue.atListener(Sound.PISTOL_MAGAZINE_OUT));
  }

  @Test
  void other_gestures_stay_silent_during_the_round() {
    startRound();
    stage.takePlayed();
    int spokenBefore = speaker.spoken().size();

    touch(game, tapTop());
    touch(game, diagonal());

    assertThat(stage.takePlayed()).isEmpty();
    assertThat(speaker.spoken()).hasSize(spokenBefore);
  }

  @Test
  void swipe_left_switches_weapons_by_sound_without_announcement() {
    startRound();
    stage.takePlayed();
    int spokenBefore = speaker.spoken().size();

    touch(game, swipeLeft());
    assertThat(stage.takePlayed()).containsExactly(SoundCue.atListener(Sound.SHOTGUN_SWITCH));
    assertThat(speaker.spoken()).hasSize(spokenBefore);
  }

  @Test
  void the_shotgun_is_heard_half_a_second_after_the_switch() {
    startRound();
    touch(game, swipeLeft());
    stage.takePlayed();

    clock.advance(500);
    touch(game, swipeDown());

    assertThat(stage.takePlayed()).containsExactly(SoundCue.atListener(Sound.SHOTGUN_SHOT));
  }

  @Test
  void swipe_left_after_the_round_does_nothing() {
    startRound();
    killFiveZombies();
    stage.takePlayed();
    int spokenBefore = speaker.spoken().size();

    touch(game, swipeLeft());

    assertThat(stage.takePlayed()).isEmpty();
    assertThat(speaker.spoken()).hasSize(spokenBefore);
  }

  @Test
  void announces_the_statistics_after_five_kills() {
    startRound();
    killFiveZombies();

    assertThat(speaker.lastSpoken()).startsWith("Tutorial geschafft. 5 Zombies in 23 Sekunden.");
  }

  @Test
  void announces_the_statistics_with_the_lethal_impact_not_with_the_shot() {
    startRound();
    killFourZombies();
    clock.advance(5000);
    game.onFrame();
    int spokenBefore = speaker.spoken().size();

    touch(game, swipeDown());
    assertThat(speaker.spoken()).hasSize(spokenBefore);

    clock.advance(TUTORIAL_FLIGHT_TIMES[4]);
    game.onFrame();
    game.onFrame();
    assertThat(speaker.spoken()).hasSize(spokenBefore + 1);
    assertThat(speaker.lastSpoken()).startsWith("Tutorial geschafft.");
  }

  @Test
  void the_main_menu_entry_after_the_tutorial_opens_the_main_menu_facing_anew() {
    startRound();
    killFiveZombies();
    heading.turnTo(FRONT + 30);
    game.onFrame();
    stage.takePlayed();

    touch(game, tap());
    assertThat(speaker.lastSpoken()).isEqualTo(MENU_OPENED);
    assertThat(stage.takePlayed()).containsExactly(SoundCue.atListener(Sound.MENU_CLOSE));

    heading.turnTo(FRONT + 90);
    game.onFrame();
    assertThat(speaker.lastSpoken()).isEqualTo("Arcade-Modus");
  }

  @Test
  void finishing_the_tutorial_offers_retry() {
    startRound();
    killFiveZombies();
    assertThat(speaker.lastSpoken())
        .startsWith("Tutorial geschafft. ")
        .endsWith("davon 5 Kopfschüsse. " + RESULT_MENU_OPENED);
    int spokenBefore = speaker.spoken().size();
    int screensBefore = display.screens().size();
    stage.takePlayed();

    touch(game, tap());

    assertThat(display.lastScreen()).isInstanceOf(RoundScreen.class);
    assertThat(display.screens().subList(screensBefore, display.screens().size()))
        .noneMatch(BriefingScreen.class::isInstance);
    assertThat(speaker.spoken()).hasSize(spokenBefore);
    assertThat(stage.takePlayed())
        .containsExactly(
            SoundCue.at(Sound.ZOMBIE_MOAN_1, ZOMBIE_SPOT),
            SoundCue.at(Sound.ZOMBIE_SHUFFLE_1, ZOMBIE_SPOT));
  }

  @Test
  void the_main_menu_hints_left_then_right_once_the_speech_ended() {
    speaker.speaking(true);
    openMenu();
    game.onFrame();
    stage.takePlayed();
    speaker.speaking(false);

    game.onFrame();
    clock.advance(299);
    game.onFrame();
    assertThat(stage.takePlayed()).isEmpty();

    clock.advance(1);
    game.onFrame();
    assertThat(stage.takePlayed())
        .containsExactly(SoundCue.hardTo(Sound.MENU_EDGE_LEFT, Turn.LEFT));

    clock.advance(250);
    game.onFrame();
    assertThat(stage.takePlayed())
        .containsExactly(SoundCue.hardTo(Sound.MENU_EDGE_RIGHT, Turn.RIGHT));
  }

  @Test
  void the_cute_main_menu_hints_with_glass() {
    settings.save(GameSettings.defaults().withMood(Mood.CUTE));
    openMenu();
    game.onFrame();
    clock.advance(300);
    game.onFrame();

    assertThat(stage.takePlayed())
        .contains(SoundCue.hardTo(Sound.MENU_EDGE_GLASS_LEFT, Turn.LEFT))
        .noneMatch(cue -> cue.sound() == Sound.MENU_EDGE_LEFT);
  }

  @Test
  void the_round_gives_no_edge_hint() {
    startRound();
    stage.takePlayed();

    for (int frame = 0; frame < 100; frame++) {
      clock.advance(100);
      game.onFrame();
    }

    assertThat(stage.takePlayed()).noneMatch(cue -> Sound.MENU_EDGES.contains(cue.sound()));
  }

  @Test
  void the_highscore_gives_no_edge_hint() {
    openMenu();
    heading.turnTo(FRONT + 90);
    game.onFrame();
    touch(game, tap());
    stage.takePlayed();

    for (int frame = 0; frame < 60; frame++) {
      clock.advance(100);
      game.onFrame();
    }

    assertThat(stage.takePlayed()).noneMatch(cue -> Sound.MENU_EDGES.contains(cue.sound()));
  }

  @Test
  void the_display_shows_the_stored_mood_from_the_start() {
    settings.save(GameSettings.defaults().withMood(Mood.CUTE));

    game.begin();

    assertThat(display.mood()).contains(Mood.CUTE);
  }

  @Test
  void the_display_shows_the_scary_mood_without_stored_settings() {
    game.begin();

    assertThat(display.mood()).contains(Mood.SCARY);
  }

  @Test
  void the_display_follows_a_change_of_the_mood_at_once() {
    openOptions();
    turnToOption(240);

    touch(game, tap());
    assertThat(settings.stored().orElseThrow().mood()).isEqualTo(Mood.CUTE);
    assertThat(display.mood()).contains(Mood.CUTE);

    touch(game, tap());
    assertThat(display.mood()).contains(Mood.SCARY);
  }

  @Test
  void the_finished_round_stays_silent() {
    startRound();
    killFiveZombies();
    stage.takePlayed();
    clock.advance(10_000);

    game.onFrame();
    touch(game, swipeDown());

    assertThat(withoutEdgeHints(stage.takePlayed())).isEmpty();
  }

  @Test
  void the_arcade_death_is_followed_by_the_statistics_three_seconds_later() {
    startArcade();
    int spokenBefore = speaker.spoken().size();

    biteToDeath();
    assertThat(stage.takePlayed()).containsExactly(SoundCue.atListener(Sound.PLAYER_DEATH));
    assertThat(speaker.spoken()).hasSize(spokenBefore);

    clock.advance(2999);
    game.onFrame();
    assertThat(speaker.spoken()).hasSize(spokenBefore);

    clock.advance(1);
    game.onFrame();
    assertThat(speaker.lastSpoken())
        .isEqualTo(
            "Du bist tot. Neuer Highscore! Keine Gegner in 34 Sekunden. 0 Schüsse, 0 Treffer,"
                + " davon 0 Kopfschüsse. "
                + RESULT_MENU_OPENED);
  }

  @Test
  void the_first_arcade_death_sets_the_highscore_of_today() {
    startArcade();
    biteToDeath();
    assertThat(highscores.stored()).isEmpty();

    clock.advance(3000);
    game.onFrame();

    assertThat(highscores.stored()).contains(new Highscore(ARCADE_DEATH_WITHOUT_KILLS, TODAY));
  }

  @Test
  void a_worse_arcade_death_keeps_the_highscore() {
    Highscore best =
        new Highscore(
            new RoundStatistics(
                RoundEnding.PLAYER_KILLED,
                Kills.none().plus(EnemyKind.ZOMBIE, 3),
                new Milliseconds(90_000),
                9,
                6,
                1),
            new CalendarDate(1, 12, 2026));
    highscores.save(best);

    startArcade();
    biteToDeath();
    clock.advance(3000);
    game.onFrame();

    assertThat(speaker.lastSpoken()).startsWith("Du bist tot. Keine Gegner in 34 Sekunden.");
    assertThat(highscores.stored()).contains(best);
  }

  @Test
  void the_tutorial_sets_no_highscore() {
    startRound();
    killFiveZombies();

    assertThat(speaker.lastSpoken()).startsWith("Tutorial geschafft. 5 Zombies");
    assertThat(highscores.stored()).isEmpty();
  }

  @Test
  void gestures_during_the_death_scream_do_nothing() {
    startArcade();
    biteToDeath();
    stage.takePlayed();
    int spokenBefore = speaker.spoken().size();

    clock.advance(1000);
    touch(game, swipeDown());
    touch(game, swipeRight());
    touch(game, tap());
    game.onFrame();

    assertThat(stage.takePlayed()).isEmpty();
    assertThat(speaker.spoken()).hasSize(spokenBefore);
  }

  @Test
  void the_listener_keeps_turning_during_the_death_scream() {
    startArcade();
    biteToDeath();

    heading.turnTo(FRONT + 90);
    game.onFrame();

    assertThat(stage.heading().direction().degrees()).isEqualTo(30);
  }

  @Test
  void dying_offers_retry_in_front_and_the_main_menu_to_the_right() {
    dieInTheArcade();

    assertThat(speaker.lastSpoken()).isEqualTo(ARCADE_DEATH_READ + " " + RESULT_MENU_OPENED);
    RecordScreen result = (RecordScreen) display.lastScreen();
    assertThat(result.heading()).isEqualTo("Game over");
    assertThat(result.buttonSlot())
        .contains(ButtonSlot.holding(Button.labeled("Erneut versuchen").withEdges(ONLY_RIGHT)));
    stage.takePlayed();

    turnInResult(30);

    assertThat(speaker.lastSpoken()).isEqualTo("Hauptmenü");
    assertThat(stage.takePlayed()).containsExactly(SoundCue.atListener(Sound.MENU_SELECT));
    assertThat(display.lastSlide()).contains(Turn.RIGHT);
    assertThat(display.lastScreen())
        .isEqualTo(
            new RecordScreen(
                result.heading(),
                result.highlight(),
                result.rows(),
                Optional.of(ButtonSlot.holding(Button.labeled("Hauptmenü").withEdges(ONLY_LEFT)))));
  }

  @Test
  void the_main_menu_entry_closes_the_result_and_opens_the_main_menu() {
    dieInTheArcade();
    turnInResult(30);
    stage.takePlayed();

    touch(game, tap());

    assertThat(stage.takePlayed()).containsExactly(SoundCue.atListener(Sound.MENU_CLOSE));
    assertThat(speaker.lastSpoken()).isEqualTo(MENU_OPENED);
    assertThat(display.lastScreen()).isInstanceOf(TitleScreen.class);
    assertThat(music.lastCall()).isEqualTo("play MENU");
  }

  @Test
  void swipe_up_in_the_result_repeats_statistics_and_selection() {
    dieInTheArcade();
    turnInResult(30);

    touch(game, swipeUp());

    assertThat(speaker.lastSpoken())
        .isEqualTo(
            ARCADE_DEATH_READ + " Hauptmenü. Dreh dich, um zu wählen, tippe zum Bestätigen.");
  }

  @Test
  void a_tap_beside_the_entries_asks_to_turn_back() {
    dieInTheArcade();
    stage.takePlayed();
    int spokenBefore = speaker.spoken().size();

    turnInResult(-60);
    assertThat(stage.takePlayed()).containsExactly(SoundCue.atListener(Sound.MENU_UNSELECT));
    assertThat(((RecordScreen) display.lastScreen()).buttonSlot()).contains(ButtonSlot.empty());
    assertThat(speaker.spoken()).hasSize(spokenBefore);

    touch(game, tap());
    assertThat(speaker.lastSpoken()).isEqualTo(SpokenMenu.NOTHING_SELECTED);

    touch(game, swipeUp());
    assertThat(speaker.lastSpoken())
        .isEqualTo(ARCADE_DEATH_READ + " " + SpokenMenu.NOTHING_SELECTED);
  }

  @Test
  void retry_in_the_arcade_counts_for_the_highscore() {
    dieInTheArcade();
    Highscore worse =
        new Highscore(
            new RoundStatistics(
                RoundEnding.PLAYER_KILLED,
                Kills.none().plus(EnemyKind.ZOMBIE, 0),
                new Milliseconds(60_000),
                0,
                0,
                0),
            new CalendarDate(1, 12, 2026));
    highscores.save(worse);

    touch(game, tap());
    assertThat(display.lastScreen()).isInstanceOf(RoundScreen.class);
    assertThat(music.lastCall()).isEqualTo("play ARCADE");
    biteToDeath();
    clock.advance(3000);
    game.onFrame();

    assertThat(speaker.lastSpoken()).startsWith("Du bist tot. Neuer Highscore!");
    assertThat(highscores.stored()).contains(new Highscore(ARCADE_DEATH_WITHOUT_KILLS, TODAY));
  }

  private static final double ARCADE_FRONT = FRONT + 60;
  private static final String ARCADE_DEATH_READ =
      "Du bist tot. Neuer Highscore! Keine Gegner in 34 Sekunden. 0 Schüsse, 0 Treffer, davon 0"
          + " Kopfschüsse.";
  private static final String RESULT_MENU_OPENED =
      "Dreh dich, um zu wählen, tippe zum Bestätigen, nach oben wischen wiederholt. Erneut"
          + " versuchen.";

  private void dieInTheArcade() {
    startArcade();
    biteToDeath();
    clock.advance(3000);
    game.onFrame();
  }

  private void turnInResult(double degreesFromFront) {
    heading.turnTo(ARCADE_FRONT + degreesFromFront);
    game.onFrame();
  }

  @Test
  void no_music_plays_before_the_first_tap() {
    game.begin();
    game.onFrame();

    assertThat(music.calls()).isEmpty();
  }

  @Test
  void opening_the_main_menu_plays_the_menu_music() {
    openMenu();

    assertThat(music.calls()).containsExactly("play MENU");
  }

  @Test
  void the_tutorial_plays_its_own_music() {
    startRound();

    assertThat(music.lastCall()).isEqualTo("play TUTORIAL");
  }

  @Test
  void the_arcade_plays_its_own_music() {
    startArcade();

    assertThat(music.lastCall()).isEqualTo("play ARCADE");
  }

  @Test
  void the_third_bite_plays_the_game_over_music_once() {
    startArcade();
    biteToDeath();
    clock.advance(3000);
    game.onFrame();
    game.onFrame();

    assertThat(music.calls())
        .containsExactly("play MENU", "play BRIEFING", "play ARCADE", "play GAME_OVER");
  }

  @Test
  void the_cleared_tutorial_stops_the_music_until_the_results_hum() {
    startRound();
    killFiveZombies();
    game.onFrame();

    clock.advance(5000);
    game.onFrame();

    assertThat(display.lastScreen()).isInstanceOf(RecordScreen.class);
    assertThat(music.calls())
        .containsExactly("play MENU", "play BRIEFING", "play TUTORIAL", "stop", "play BRIEFING");
  }

  @Test
  void the_cute_results_stay_silent() {
    settings.save(GameSettings.defaults().withMood(Mood.CUTE));
    startRound();
    killFiveZombies();
    clock.advance(5000);
    game.onFrame();

    assertThat(display.lastScreen()).isInstanceOf(RecordScreen.class);
    assertThat(music.lastCall()).isEqualTo("stop");
  }

  @Test
  void the_game_over_music_plays_on_through_the_results() {
    startArcade();
    biteToDeath();
    clock.advance(5000);
    game.onFrame();

    assertThat(display.lastScreen()).isInstanceOf(RecordScreen.class);
    assertThat(music.lastCall()).isEqualTo("play GAME_OVER");
  }

  @Test
  void the_menu_music_returns_with_the_main_menu() {
    startArcade();
    biteToDeath();
    clock.advance(3000);
    game.onFrame();
    turnInResult(30);

    touch(game, tap());

    assertThat(music.lastCall()).isEqualTo("play MENU");
  }

  @Test
  void swipe_up_before_the_first_tap_repeats_the_instructions() {
    game.begin();

    touch(game, swipeUp());

    assertThat(speaker.spoken()).containsExactly(HOW_TO_OPEN_MENU, HOW_TO_OPEN_MENU);
    assertThat(music.calls()).isEmpty();
  }

  @Test
  void swipe_up_in_the_main_menu_names_the_selection_and_how_to_choose() {
    openMenu();
    heading.turnTo(FRONT + 60);
    game.onFrame();

    touch(game, swipeUp());

    assertThat(speaker.lastSpoken())
        .isEqualTo("Hauptmenü. Arcade-Modus. Dreh dich, um zu wählen, tippe zum Bestätigen.");
  }

  @Test
  void swipe_up_in_the_main_menu_without_selection_asks_to_turn_back() {
    openMenu();
    heading.turnTo(FRONT - 70);
    game.onFrame();

    touch(game, swipeUp());

    assertThat(speaker.lastSpoken())
        .isEqualTo("Hauptmenü. Kein Menüpunkt ausgewählt. Dreh dich zurück nach vorne.");
  }

  @Test
  void swipe_up_in_the_tutorial_explains_the_gestures_and_the_status() {
    startRound();
    touch(game, swipeDown());
    stage.takePlayed();

    touch(game, swipeUp());

    assertThat(speaker.lastSpoken())
        .isEqualTo(GESTURES + " Pistole, 14 von 15 Schuss. 3 von 3 Leben.");
    assertThat(stage.takePlayed()).isEmpty();
  }

  @Test
  void swipe_up_in_the_arcade_tells_the_status_only() {
    startArcade();
    playUntilHeard(Sound.ZOMBIE_BITE);
    touch(game, swipeDown());
    touch(game, swipeRight());

    touch(game, swipeUp());

    assertThat(speaker.lastSpoken()).isEqualTo("Pistole, lädt nach. 2 von 3 Leben.");
  }

  @Test
  void swipe_up_between_death_and_statistics_says_nothing() {
    startArcade();
    biteToDeath();
    int spokenBefore = speaker.spoken().size();

    touch(game, swipeUp());

    assertThat(speaker.spoken()).hasSize(spokenBefore);
  }

  @Test
  void swipe_up_after_the_statistics_repeats_them_with_the_selected_entry() {
    dieInTheArcade();

    touch(game, swipeUp());

    assertThat(speaker.lastSpoken())
        .isEqualTo(
            ARCADE_DEATH_READ
                + " Erneut versuchen. Dreh dich, um zu wählen, tippe zum Bestätigen.");
  }

  @Test
  void the_highscore_lies_right_of_arcade_and_the_options_right_of_it() {
    openMenu();

    heading.turnTo(FRONT + 90);
    game.onFrame();
    assertThat(speaker.lastSpoken()).isEqualTo("Highscore");

    heading.turnTo(FRONT + 120);
    game.onFrame();
    assertThat(speaker.lastSpoken()).isEqualTo("Optionen");
  }

  @Test
  void a_tap_on_highscore_reads_the_record_with_back_selected() {
    highscores.save(RECORD);

    openHighscore();

    assertThat(speaker.lastSpoken()).isEqualTo("Highscore. " + RECORD_READ + " " + HOW_TO_RETURN);
    assertThat(stage.takePlayed()).containsExactly(SoundCue.atListener(Sound.MENU_OPEN));
  }

  @Test
  void the_highscore_lists_each_figure_of_the_record_as_a_separate_phrase() {
    highscores.save(RECORD);

    openHighscore();

    assertThat(speaker.phrasesOfLastSpoken())
        .containsExactly(
            "Highscore.",
            "23 Zombies",
            "in 4 Minuten 12.",
            "80 Schüsse,",
            "60 Treffer,",
            "davon 9 Kopfschüsse.",
            "Erzielt am 23. Dezember 2026.",
            HOW_TO_RETURN);
  }

  @Test
  void a_tap_on_highscore_without_record_invites_to_the_arcade() {
    openHighscore();

    assertThat(speaker.lastSpoken())
        .isEqualTo(
            "Highscore. Noch kein Highscore. Spiele den Arcade-Modus, um einen aufzustellen. "
                + HOW_TO_RETURN);
  }

  @Test
  void turning_right_in_the_highscore_reads_the_record_and_back_names_back() {
    highscores.save(RECORD);
    openHighscore();
    stage.takePlayed();

    turnToHighscoreItem(30);
    assertThat(speaker.lastSpoken()).isEqualTo(RECORD_READ);
    assertThat(stage.takePlayed()).containsExactly(SoundCue.atListener(Sound.MENU_SELECT));

    turnToHighscoreItem(0);
    assertThat(speaker.lastSpoken()).isEqualTo("Zurück");
  }

  @Test
  void a_tap_on_the_record_reads_it_again() {
    highscores.save(RECORD);
    openHighscore();
    turnToHighscoreItem(30);
    stage.takePlayed();

    touch(game, tap());

    assertThat(speaker.spoken()).endsWith(RECORD_READ, RECORD_READ);
    assertThat(stage.takePlayed()).isEmpty();
  }

  @Test
  void the_record_without_highscore_repeats_the_invitation() {
    openHighscore();

    turnToHighscoreItem(30);

    assertThat(speaker.lastSpoken())
        .isEqualTo("Noch kein Highscore. Spiele den Arcade-Modus, um einen aufzustellen.");
  }

  @Test
  void back_returns_to_the_main_menu_at_the_highscore_without_restarting_the_music() {
    openHighscore();

    touch(game, tap());

    assertThat(speaker.lastSpoken()).isEqualTo("Hauptmenü. Highscore");
    assertThat(music.calls()).containsExactly("play MENU");

    heading.turnTo(FRONT + 60);
    game.onFrame();
    assertThat(speaker.lastSpoken()).isEqualTo("Arcade-Modus");
  }

  @Test
  void swipe_up_in_the_highscore_repeats_the_selected_item() {
    highscores.save(RECORD);
    openHighscore();

    touch(game, swipeUp());
    assertThat(speaker.lastSpoken())
        .isEqualTo("Highscore. Zurück. Tippe, um zum Hauptmenü zurückzukehren.");

    turnToHighscoreItem(30);
    touch(game, swipeUp());
    assertThat(speaker.lastSpoken()).isEqualTo("Highscore. " + RECORD_READ);

    turnToHighscoreItem(-40);
    touch(game, swipeUp());
    assertThat(speaker.lastSpoken())
        .isEqualTo("Highscore. Kein Menüpunkt ausgewählt. Dreh dich zurück nach vorne.");
  }

  @Test
  void a_tap_without_selection_in_the_highscore_asks_to_turn_back() {
    openHighscore();
    turnToHighscoreItem(-40);

    touch(game, tap());

    assertThat(speaker.lastSpoken())
        .isEqualTo("Kein Menüpunkt ausgewählt. Dreh dich zurück nach vorne.");
  }

  @Test
  void other_swipes_in_the_highscore_do_nothing() {
    highscores.save(RECORD);
    openHighscore();
    stage.takePlayed();
    int spokenBefore = speaker.spoken().size();

    touch(game, swipeRight());
    touch(game, swipeLeft());
    touch(game, swipeDown());

    assertThat(speaker.spoken()).hasSize(spokenBefore);
    assertThat(stage.takePlayed()).isEmpty();
    assertThat(highscores.stored()).contains(RECORD);
  }

  @Test
  void a_tap_on_options_opens_them_with_back_selected() {
    openOptions();

    assertThat(speaker.lastSpoken())
        .isEqualTo(
            "Optionen. Dreh dich, um zu wählen, tippe zum Bestätigen, nach oben wischen"
                + " wiederholt. Zurück.");
    assertThat(stage.takePlayed()).containsExactly(SoundCue.atListener(Sound.MENU_OPEN));
  }

  @Test
  void back_returns_to_the_main_menu_at_the_options_without_restarting_the_music() {
    openOptions();

    touch(game, tap());

    assertThat(speaker.lastSpoken()).isEqualTo("Hauptmenü. Optionen");
    assertThat(music.calls()).containsExactly("play MENU");

    heading.turnTo(FRONT + 60);
    game.onFrame();
    assertThat(speaker.lastSpoken()).isEqualTo("Arcade-Modus");
  }

  @Test
  void the_options_fix_straight_ahead_anew() {
    openOptions();

    turnToOption(120);

    assertThat(speaker.lastSpoken())
        .isEqualTo(
            "Musiklautstärke an, 50 Prozent. Tippe zum Ein- und Ausschalten. Wische nach rechts für"
                + " lauter, nach links für leiser.");
  }

  @Test
  void the_hint_comes_only_with_the_first_selection_of_each_visit() {
    openOptions();
    turnToOption(120);
    turnToOption(0);
    assertThat(speaker.lastSpoken()).isEqualTo("Zurück. Tippe, um zum Hauptmenü zurückzukehren.");

    turnToOption(120);

    assertThat(speaker.lastSpoken()).isEqualTo("Musiklautstärke an, 50 Prozent.");
  }

  @Test
  void swiping_right_and_left_changes_the_music_volume_and_saves_it() {
    openOptions();
    turnToOption(120);

    touch(game, swipeRight());
    assertThat(speaker.lastSpoken()).isEqualTo("Musiklautstärke an, 60 Prozent.");
    assertThat(music.volume()).isEqualTo(new Volume(60));

    touch(game, swipeLeft());
    touch(game, swipeLeft());
    assertThat(speaker.lastSpoken()).isEqualTo("Musiklautstärke an, 40 Prozent.");
    assertThat(music.volume()).isEqualTo(new Volume(40));
    assertThat(settings.stored().orElseThrow().audio().music().level()).isEqualTo(new Volume(40));
  }

  @Test
  void a_tap_switches_the_music_off_and_on_again() {
    openOptions();
    turnToOption(120);

    touch(game, tap());
    assertThat(speaker.lastSpoken()).isEqualTo("Musiklautstärke aus, 50 Prozent.");
    assertThat(music.volume()).isEqualTo(Volume.SILENT);

    touch(game, swipeRight());
    assertThat(speaker.lastSpoken()).isEqualTo("Musiklautstärke aus, 60 Prozent.");
    assertThat(music.volume()).isEqualTo(Volume.SILENT);

    touch(game, tap());
    assertThat(speaker.lastSpoken()).isEqualTo("Musiklautstärke an, 60 Prozent.");
    assertThat(music.volume()).isEqualTo(new Volume(60));
  }

  @Test
  void the_effects_preview_the_shot_at_the_new_level_even_when_off() {
    openOptions();
    turnToOption(90);
    touch(game, tap());
    assertThat(speaker.lastSpoken()).isEqualTo("Effektlautstärke aus, 100 Prozent.");
    assertThat(stage.volume()).isEqualTo(Volume.SILENT);

    touch(game, swipeLeft());

    assertThat(speaker.lastSpoken()).isEqualTo("Effektlautstärke aus, 90 Prozent.");
    assertThat(stage.previews())
        .containsExactly(new RecordingSoundStage.Preview(Sound.PISTOL_SHOT, new Volume(90)));
    assertThat(stage.volume()).isEqualTo(Volume.SILENT);
  }

  @Test
  void the_previewed_shot_flashes_nothing() {
    openOptions();
    turnToOption(90);
    touch(game, tap());

    touch(game, swipeLeft());

    assertThat(stage.previews()).isNotEmpty();
    assertThat(display.flashes()).isEmpty();
  }

  @Test
  void louder_than_one_hundred_percent_is_refused() {
    openOptions();
    turnToOption(90);

    touch(game, swipeRight());

    assertThat(speaker.lastSpoken()).isEqualTo("100 Prozent, lauter geht nicht.");
    assertThat(stage.previews())
        .containsExactly(new RecordingSoundStage.Preview(Sound.PISTOL_SHOT, Volume.FULL));
  }

  @Test
  void speech_stops_at_twenty_percent_and_speaks_at_its_new_volume() {
    openOptions();
    turnToOption(60);

    for (int step = 0; step < 8; step++) {
      touch(game, swipeLeft());
    }
    assertThat(speaker.lastSpoken()).isEqualTo("Sprachlautstärke 20 Prozent.");
    assertThat(speaker.volumeOfLastSpoken()).isEqualTo(new Volume(20));

    touch(game, swipeLeft());
    assertThat(speaker.lastSpoken()).isEqualTo("20 Prozent, leiser geht nicht.");
  }

  @Test
  void a_tap_on_speech_explains_that_it_stays_on() {
    openOptions();
    turnToOption(60);

    touch(game, tap());

    assertThat(speaker.lastSpoken()).isEqualTo("Die Sprache lässt sich nicht ausschalten.");
    assertThat(speaker.volume()).isEqualTo(Volume.FULL);
  }

  @Test
  void swipes_on_back_do_nothing() {
    openOptions();
    int spokenBefore = speaker.spoken().size();

    touch(game, swipeRight());
    touch(game, swipeLeft());
    touch(game, swipeDown());

    assertThat(speaker.spoken()).hasSize(spokenBefore);
    assertThat(settings.stored()).isEmpty();
  }

  @Test
  void a_tap_without_selection_in_the_options_asks_to_turn_back() {
    openOptions();
    turnToOption(-40);

    touch(game, tap());

    assertThat(speaker.lastSpoken())
        .isEqualTo("Kein Menüpunkt ausgewählt. Dreh dich zurück nach vorne.");
  }

  @Test
  void swipe_up_in_the_options_names_item_state_and_hint() {
    openOptions();
    turnToOption(120);

    touch(game, swipeUp());

    assertThat(speaker.lastSpoken())
        .isEqualTo(
            "Optionen. Musiklautstärke an, 50 Prozent. Tippe zum Ein- und Ausschalten. Wische nach rechts"
                + " für lauter, nach links für leiser.");
  }

  @Test
  void the_speech_rate_lies_right_of_back_and_starts_at_one_hundred_percent() {
    openOptions();

    turnToOption(30);

    assertThat(speaker.lastSpoken())
        .isEqualTo(
            "Sprechtempo 100 Prozent. Tippe, um auf 100 Prozent zurückzusetzen. Wische nach"
                + " rechts für schneller, nach links für langsamer.");
  }

  @Test
  void swiping_right_speeds_up_the_speech_already_for_the_announcement_and_saves_it() {
    openOptions();
    turnToOption(30);

    touch(game, swipeRight());

    assertThat(speaker.lastSpoken()).isEqualTo("Sprechtempo 110 Prozent.");
    assertThat(speaker.speechRateOfLastSpoken()).isEqualTo(new SpeechRate(110));
    assertThat(settings.stored().orElseThrow().audio().speechRate()).isEqualTo(new SpeechRate(110));
  }

  @Test
  void the_speech_rate_stops_at_fifty_and_two_hundred_percent() {
    openOptions();
    turnToOption(30);

    for (int step = 0; step < 5; step++) {
      touch(game, swipeLeft());
    }
    assertThat(speaker.lastSpoken()).isEqualTo("Sprechtempo 50 Prozent.");
    touch(game, swipeLeft());
    assertThat(speaker.lastSpoken()).isEqualTo("50 Prozent, langsamer geht nicht.");

    for (int step = 0; step < 15; step++) {
      touch(game, swipeRight());
    }
    assertThat(speaker.lastSpoken()).isEqualTo("Sprechtempo 200 Prozent.");
    touch(game, swipeRight());
    assertThat(speaker.lastSpoken()).isEqualTo("200 Prozent, schneller geht nicht.");
    assertThat(speaker.speechRateOfLastSpoken()).isEqualTo(new SpeechRate(200));
  }

  @Test
  void a_tap_on_the_speech_rate_resets_it_to_one_hundred_percent() {
    openOptions();
    turnToOption(30);
    touch(game, swipeLeft());
    touch(game, swipeLeft());

    touch(game, tap());

    assertThat(speaker.lastSpoken()).isEqualTo("Sprechtempo 100 Prozent.");
    assertThat(speaker.speechRateOfLastSpoken()).isEqualTo(SpeechRate.NORMAL);
    assertThat(settings.stored().orElseThrow().audio().speechRate()).isEqualTo(SpeechRate.NORMAL);
  }

  @Test
  void begin_applies_the_default_settings_when_none_are_saved() {
    game.begin();

    assertThat(music.volume()).isEqualTo(new Volume(50));
    assertThat(speaker.volume()).isEqualTo(Volume.FULL);
    assertThat(stage.volume()).isEqualTo(Volume.FULL);
    assertThat(speaker.speechRate()).isEqualTo(SpeechRate.NORMAL);
  }

  @Test
  void begin_applies_the_saved_settings() {
    settings.save(
        GameSettings.defaults()
            .withAudio(
                AudioSettings.defaults()
                    .quieter(AudioChannel.MUSIC)
                    .quieter(AudioChannel.SPEECH)
                    .toggled(AudioChannel.EFFECTS)
                    .slower()));

    game.begin();

    assertThat(music.volume()).isEqualTo(new Volume(40));
    assertThat(speaker.volume()).isEqualTo(new Volume(90));
    assertThat(stage.volume()).isEqualTo(Volume.SILENT);
    assertThat(speaker.speechRate()).isEqualTo(new SpeechRate(90));
  }

  @Test
  void a_two_finger_tap_pauses_the_round() {
    startRound();
    stage.takePlayed();

    twoFingerTap(game);

    assertThat(stage.takePlayed()).containsExactly(SoundCue.atListener(Sound.MENU_OPEN));
    assertThat(speaker.lastSpoken()).isEqualTo(PAUSED_WITH_MAP);
  }

  @Test
  void a_tap_at_the_bottom_does_not_pause_the_round() {
    startRound();
    String spokenAtStart = speaker.lastSpoken();
    stage.takePlayed();

    touch(game, tapBottom());

    assertThat(stage.takePlayed()).isEmpty();
    assertThat(speaker.lastSpoken()).isEqualTo(spokenAtStart);
  }

  @Test
  void a_tap_at_the_bottom_does_not_pause_the_arcade() {
    startArcade();
    String spokenAtStart = speaker.lastSpoken();
    stage.takePlayed();

    touch(game, tapBottom());

    assertThat(stage.takePlayed()).extracting(SoundCue::sound).doesNotContain(Sound.MENU_OPEN);
    assertThat(speaker.lastSpoken()).isEqualTo(spokenAtStart);
    assertThat(music.calls()).doesNotContain("muffle");
  }

  @Test
  void a_two_finger_tap_in_the_main_menu_does_nothing() {
    openMenu();
    stage.takePlayed();
    int spokenBefore = speaker.spoken().size();

    twoFingerTap(game);

    assertThat(stage.takePlayed()).isEmpty();
    assertThat(speaker.spoken()).hasSize(spokenBefore);
  }

  @Test
  void a_two_finger_tap_in_the_arcade_pause_does_nothing() {
    startArcade();
    twoFingerTap(game);
    stage.takePlayed();
    int spokenBefore = speaker.spoken().size();

    twoFingerTap(game);

    assertThat(stage.takePlayed()).isEmpty();
    assertThat(speaker.spoken()).hasSize(spokenBefore);
    assertThat(display.lastScreen())
        .isEqualTo(menuWith("Pause", button("Weiter").withEdges(ONLY_RIGHT)));
  }

  @Test
  void a_tap_at_the_bottom_after_the_round_does_not_pause() {
    startRound();
    killFiveZombies();
    heading.turnTo(FRONT + 30);
    game.onFrame();

    touch(game, tapBottom());

    assertThat(speaker.lastSpoken()).isEqualTo(MENU_OPENED);
  }

  @Test
  void the_zombie_stands_still_during_the_pause() {
    startArcade();
    clock.advance(BEFORE_THE_PAUSE);
    game.onFrame();
    twoFingerTap(game);
    stage.takePlayed();

    clock.advance(30_000);
    game.onFrame();
    assertThat(stage.takePlayed()).isEmpty();

    touch(game, tap());
    assertThat(playUntilHeard(Sound.ZOMBIE_BITE)).isEqualTo(FIRST_ZOMBIE_BITE - BEFORE_THE_PAUSE);
  }

  @Test
  void the_bullet_lands_only_after_continuing() {
    startRound();
    touch(game, swipeDown());
    twoFingerTap(game);
    clock.advance(1000);
    game.onFrame();

    touch(game, tap());
    assertThat(stage.takePlayed()).extracting(SoundCue::sound).doesNotContain(Sound.HEADSHOT);

    clock.advance(FLIGHT_TIME - 1);
    game.onFrame();
    assertThat(stage.takePlayed()).extracting(SoundCue::sound).doesNotContain(Sound.HEADSHOT);

    clock.advance(1);
    game.onFrame();
    assertThat(stage.takePlayed()).extracting(SoundCue::sound).contains(Sound.HEADSHOT);
  }

  @Test
  void the_dead_zombie_falls_only_after_continuing() {
    startRound();
    touch(game, swipeDown());
    clock.advance(FLIGHT_TIME);
    game.onFrame();
    twoFingerTap(game);
    clock.advance(5000);
    game.onFrame();

    touch(game, tap());
    clock.advance(999);
    game.onFrame();
    assertThat(stage.takePlayed()).extracting(SoundCue::sound).doesNotContain(Sound.ZOMBIE_FALL);

    clock.advance(1);
    game.onFrame();
    assertThat(stage.takePlayed()).extracting(SoundCue::sound).contains(Sound.ZOMBIE_FALL);
  }

  @Test
  void the_statistics_leave_out_the_paused_time() {
    startRound();
    twoFingerTap(game);
    clock.advance(60_000);
    game.onFrame();
    touch(game, tap());

    killFiveZombies();

    assertThat(speaker.lastSpoken()).startsWith("Tutorial geschafft. 5 Zombies in 23 Sekunden.");
  }

  @Test
  void the_pause_fixes_straight_ahead_and_offers_the_options_and_the_main_menu_to_the_right() {
    startRound();
    heading.turnTo(FRONT + 20);
    twoFingerTap(game);
    stage.takePlayed();

    heading.turnTo(FRONT + 50);
    game.onFrame();
    assertThat(speaker.lastSpoken()).isEqualTo("Optionen");
    assertThat(stage.takePlayed()).containsExactly(SoundCue.atListener(Sound.MENU_SELECT));

    heading.turnTo(FRONT + 80);
    game.onFrame();
    assertThat(speaker.lastSpoken()).isEqualTo("Hauptmenü");
    assertThat(stage.takePlayed()).containsExactly(SoundCue.atListener(Sound.MENU_SELECT));

    heading.turnTo(FRONT + 20);
    game.onFrame();
    assertThat(speaker.lastSpoken()).isEqualTo("Weiter");
  }

  @Test
  void leaving_the_pause_menu_plays_the_unselect_sound_without_announcement() {
    startRound();
    twoFingerTap(game);
    stage.takePlayed();
    int spokenBefore = speaker.spoken().size();

    heading.turnTo(FRONT - 40);
    game.onFrame();

    assertThat(stage.takePlayed()).containsExactly(SoundCue.atListener(Sound.MENU_UNSELECT));
    assertThat(speaker.spoken()).hasSize(spokenBefore);
  }

  @Test
  void swipe_up_in_the_pause_names_item_how_to_choose_and_status() {
    startRound();
    touch(game, swipeDown());
    twoFingerTap(game);

    touch(game, swipeUp());

    assertThat(speaker.lastSpoken())
        .isEqualTo(
            "Pause. Weiter. Dreh dich, um zu wählen, tippe zum Bestätigen, mit zwei Fingern"
                + " tippen beschreibt die Umgebung. Pistole, 14 von 15 Schuss. 3 von 3 Leben.");
  }

  @Test
  void swipe_up_in_the_pause_without_selection_asks_to_turn_back() {
    startArcade();
    twoFingerTap(game);
    heading.turnTo(FRONT - 40);
    game.onFrame();

    touch(game, swipeUp());

    assertThat(speaker.lastSpoken())
        .isEqualTo(
            "Pause. Kein Menüpunkt ausgewählt. Dreh dich zurück nach vorne. Pistole, 15 von 15"
                + " Schuss. 3 von 3 Leben.");
  }

  @Test
  void a_tap_without_selection_in_the_pause_asks_to_turn_back() {
    startRound();
    twoFingerTap(game);
    heading.turnTo(FRONT - 40);
    game.onFrame();
    stage.takePlayed();

    touch(game, tapTop());

    assertThat(speaker.lastSpoken())
        .isEqualTo("Kein Menüpunkt ausgewählt. Dreh dich zurück nach vorne.");
    assertThat(stage.takePlayed()).isEmpty();
  }

  @Test
  void sideways_swipes_in_the_pause_stay_silent() {
    startRound();
    twoFingerTap(game);
    stage.takePlayed();
    int spokenBefore = speaker.spoken().size();

    touch(game, swipeRight());
    touch(game, swipeLeft());

    assertThat(stage.takePlayed()).isEmpty();
    assertThat(speaker.spoken()).hasSize(spokenBefore);
  }

  @Test
  void continue_keeps_straight_ahead_of_the_round() {
    startRound();
    heading.turnTo(FRONT + 10);
    twoFingerTap(game);
    stage.takePlayed();

    touch(game, tapTop());
    assertThat(stage.takePlayed()).containsExactly(SoundCue.atListener(Sound.MENU_CLOSE));
    assertThat(speaker.lastSpoken()).isEqualTo("Weiter.");

    heading.turnTo(FRONT);
    shootAndLetTheBulletLand();
    assertThat(stage.takePlayed()).extracting(SoundCue::sound).contains(Sound.HEADSHOT);
  }

  @Test
  void the_main_menu_from_the_pause_drops_the_round() {
    startRound();
    twoFingerTap(game);
    heading.turnTo(FRONT + 60);
    game.onFrame();

    touch(game, tap());
    assertThat(speaker.lastSpoken()).isEqualTo(MENU_OPENED);
    assertThat(music.lastCall()).isEqualTo("play MENU");

    clock.advance(60_000);
    game.onFrame();
    heading.turnTo(FRONT + 120);
    game.onFrame();
    assertThat(speaker.lastSpoken()).isEqualTo("Arcade-Modus");
    assertThat(speaker.spoken()).noneMatch(text -> text.startsWith("Tutorial geschafft"));
  }

  @Test
  void the_level_music_runs_muffled_during_the_pause() {
    startRound();

    twoFingerTap(game);
    assertThat(music.lastCall()).isEqualTo("muffle");

    touch(game, tap());
    assertThat(music.calls())
        .containsExactly("play MENU", "play BRIEFING", "play TUTORIAL", "muffle", "unmuffle");
  }

  @Test
  void the_main_menu_from_the_pause_plays_the_menu_music_unmuffled() {
    startArcade();
    twoFingerTap(game);
    heading.turnTo(FRONT + 120);
    game.onFrame();

    touch(game, tap());

    assertThat(music.calls())
        .containsExactly(
            "play MENU", "play BRIEFING", "play ARCADE", "muffle", "unmuffle", "play MENU");
  }

  @Test
  void a_tap_on_options_in_the_pause_opens_them_with_back_selected() {
    openOptionsFromPause();

    assertThat(speaker.lastSpoken())
        .isEqualTo(
            "Optionen. Dreh dich, um zu wählen, tippe zum Bestätigen, nach oben wischen"
                + " wiederholt. Zurück.");
    assertThat(stage.takePlayed()).containsExactly(SoundCue.atListener(Sound.MENU_OPEN));
  }

  @Test
  void back_in_the_options_from_the_pause_hints_at_the_pause() {
    openOptionsFromPause();

    turnToOptionFromPause(120);
    turnToOptionFromPause(0);
    assertThat(speaker.lastSpoken()).isEqualTo("Zurück. Tippe, um zur Pause zurückzukehren.");

    touch(game, swipeUp());
    assertThat(speaker.lastSpoken())
        .isEqualTo("Optionen. Zurück. Tippe, um zur Pause zurückzukehren.");
  }

  @Test
  void back_returns_to_the_pause_at_the_options_facing_the_front_of_the_pause() {
    openOptionsFromPause();
    stage.takePlayed();

    touch(game, tap());
    assertThat(stage.takePlayed()).containsExactly(SoundCue.atListener(Sound.MENU_CLOSE));
    assertThat(speaker.lastSpoken()).isEqualTo("Pause. Optionen");

    heading.turnTo(FRONT);
    game.onFrame();
    assertThat(speaker.lastSpoken()).isEqualTo("Weiter");
  }

  @Test
  void back_to_the_pause_without_item_in_view_asks_to_turn_back() {
    openOptionsFromPause();
    heading.turnTo(FRONT - 40);

    touch(game, tap());

    assertThat(speaker.lastSpoken())
        .isEqualTo("Pause. Kein Menüpunkt ausgewählt. Dreh dich zurück nach vorne.");
  }

  @Test
  void the_zombie_stands_still_and_the_music_stays_muffled_in_the_options_from_the_pause() {
    startArcade();
    clock.advance(BEFORE_THE_PAUSE);
    game.onFrame();
    twoFingerTap(game);
    heading.turnTo(FRONT + 90);
    game.onFrame();
    touch(game, tap());
    stage.takePlayed();

    clock.advance(60_000);
    game.onFrame();
    assertThat(stage.takePlayed()).isEmpty();

    touch(game, tap());
    assertThat(music.calls())
        .containsExactly("play MENU", "play BRIEFING", "play ARCADE", "muffle");

    heading.turnTo(FRONT + 60);
    game.onFrame();
    touch(game, tap());
    assertThat(music.calls())
        .containsExactly("play MENU", "play BRIEFING", "play ARCADE", "muffle", "unmuffle");

    assertThat(playUntilHeard(Sound.ZOMBIE_BITE)).isEqualTo(FIRST_ZOMBIE_BITE - BEFORE_THE_PAUSE);
  }

  @Test
  void the_statistics_leave_out_the_time_in_the_options_from_the_pause() {
    openOptionsFromPause();
    clock.advance(60_000);
    game.onFrame();
    touch(game, tap());
    continueFromThePause();

    killFiveZombies();

    assertThat(speaker.lastSpoken()).startsWith("Tutorial geschafft. 5 Zombies in 23 Sekunden.");
  }

  @Test
  void hiding_the_page_in_the_options_from_the_pause_changes_nothing() {
    openOptionsFromPause();
    int spokenBefore = speaker.spoken().size();

    game.onHidden();
    game.onVisible();

    assertThat(speaker.spoken()).hasSize(spokenBefore);
    assertThat(music.calls())
        .containsExactly("play MENU", "play BRIEFING", "play TUTORIAL", "muffle");

    touch(game, tap());
    assertThat(speaker.lastSpoken()).isEqualTo("Pause. Optionen");
  }

  @Test
  void the_aim_assist_switched_on_in_the_pause_is_heard_after_continuing() {
    openOptionsFromPause();
    turnToOptionFromPause(150);
    touch(game, tap());
    turnToOptionFromPause(0);
    touch(game, tap());
    continueFromThePause();
    heading.turnTo(FRONT + 30);
    game.onFrame();
    stage.takePlayed();

    heading.turnTo(FRONT);
    game.onFrame();

    assertThat(stage.takePlayed()).contains(SoundCue.atListener(Sound.AIM_CRITICAL_ON));
  }

  @Test
  void continue_after_the_options_keeps_straight_ahead_of_the_round() {
    startRound();
    heading.turnTo(FRONT + 10);
    touch(game, tap());
    heading.turnTo(FRONT + 40);
    game.onFrame();
    touch(game, tap());
    touch(game, tap());
    heading.turnTo(FRONT + 10);
    game.onFrame();
    touch(game, tap());
    stage.takePlayed();

    heading.turnTo(FRONT);
    shootAndLetTheBulletLand();

    assertThat(stage.takePlayed()).extracting(SoundCue::sound).contains(Sound.HEADSHOT);
  }

  @Test
  void hiding_the_page_stops_the_round_at_once_without_announcement() {
    startArcade();
    clock.advance(BEFORE_THE_PAUSE);
    game.onFrame();
    stage.takePlayed();
    int spokenBefore = speaker.spoken().size();

    game.onHidden();
    clock.advance(60_000);
    game.onFrame();

    assertThat(music.lastCall()).isEqualTo("muffle");
    assertThat(stage.takePlayed()).isEmpty();
    assertThat(speaker.spoken()).hasSize(spokenBefore);
  }

  @Test
  void returning_to_the_page_opens_the_pause_facing_anew() {
    startArcade();
    clock.advance(BEFORE_THE_PAUSE);
    game.onFrame();
    game.onHidden();
    clock.advance(60_000);
    heading.turnTo(FRONT + 90);

    game.onVisible();
    assertThat(speaker.lastSpoken()).isEqualTo(PAUSED);
    assertThat(stage.takePlayed()).endsWith(SoundCue.atListener(Sound.MENU_OPEN));

    game.onFrame();
    assertThat(stage.takePlayed()).isEmpty();

    touch(game, tap());
    assertThat(playUntilHeard(Sound.ZOMBIE_BITE)).isEqualTo(FIRST_ZOMBIE_BITE - BEFORE_THE_PAUSE);
  }

  @Test
  void hiding_the_page_in_the_menu_changes_nothing() {
    openMenu();
    int spokenBefore = speaker.spoken().size();

    game.onHidden();
    game.onVisible();

    assertThat(speaker.spoken()).hasSize(spokenBefore);
    assertThat(music.calls()).containsExactly("play MENU");
  }

  @Test
  void hiding_the_page_in_the_pause_changes_nothing() {
    startRound();
    twoFingerTap(game);
    int spokenBefore = speaker.spoken().size();

    game.onHidden();
    game.onVisible();

    assertThat(speaker.spoken()).hasSize(spokenBefore);
    assertThat(music.calls())
        .containsExactly("play MENU", "play BRIEFING", "play TUTORIAL", "muffle");
  }

  @Test
  void hiding_the_page_after_the_round_changes_nothing() {
    startArcade();
    biteToDeath();
    int spokenBefore = speaker.spoken().size();

    game.onHidden();
    game.onVisible();
    clock.advance(3000);
    game.onFrame();

    assertThat(speaker.spoken()).hasSize(spokenBefore + 1);
    assertThat(speaker.lastSpoken()).startsWith("Du bist tot.");
  }

  @Test
  void a_hit_is_felt_with_the_impact_not_with_the_shot() {
    startArcade();
    haptics.takeFelt();

    touch(game, swipeDown());
    assertThat(haptics.takeFelt()).isEmpty();

    clock.advance(ARCADE_FLIGHT_TIME);
    game.onFrame();
    assertThat(haptics.takeFelt()).containsExactly(Vibration.HEADSHOT);
  }

  @Test
  void a_body_hit_is_felt_as_a_hit() {
    startRound();
    heading.turnTo(FRONT + 5);
    haptics.takeFelt();

    touch(game, swipeDown());
    clock.advance(FLIGHT_TIME);
    game.onFrame();

    assertThat(haptics.takeFelt()).containsExactly(Vibration.HIT);
  }

  @Test
  void a_miss_is_not_felt() {
    startRound();
    heading.turnTo(FRONT + 90);
    haptics.takeFelt();

    touch(game, swipeDown());
    clock.advance(2000);
    game.onFrame();

    assertThat(haptics.takeFelt()).isEmpty();
  }

  @Test
  void bites_and_death_are_felt() {
    startArcade();
    haptics.takeFelt();

    biteToDeath();

    assertThat(haptics.takeFelt()).containsExactly(Vibration.BITE, Vibration.BITE, Vibration.DEATH);
  }

  @Test
  void the_main_menu_is_felt() {
    openMenu();

    heading.turnTo(FRONT + 30);
    game.onFrame();
    clock.advance(100);
    heading.turnTo(FRONT - 70);
    game.onFrame();
    clock.advance(100);
    heading.turnTo(FRONT);
    game.onFrame();
    touch(game, tap());

    assertThat(haptics.takeFelt())
        .containsExactly(
            Vibration.MENU_SELECT,
            Vibration.MENU_UNSELECT,
            Vibration.MENU_SELECT,
            Vibration.MENU_TRANSITION);
  }

  @Test
  void the_pause_menu_is_felt() {
    startRound();
    haptics.takeFelt();
    clock.advance(100);

    twoFingerTap(game);
    clock.advance(100);
    heading.turnTo(FRONT + 30);
    game.onFrame();

    assertThat(haptics.takeFelt())
        .containsExactly(Vibration.MENU_TRANSITION, Vibration.MENU_SELECT);
  }

  @Test
  void the_options_on_the_iphone_offer_no_vibration() {
    openOptions();
    turnToOption(150);

    turnToOption(210);

    assertThat(speaker.lastSpoken()).startsWith("Farben normal.");
  }

  @Test
  void nothing_lies_right_of_the_mood_on_the_iphone() {
    openOptions();
    turnToOption(240);

    turnToOption(270);

    assertThat(stage.takePlayed()).endsWith(SoundCue.atListener(Sound.MENU_UNSELECT));
    assertThat(speaker.lastSpoken()).startsWith("Stimmung gruselig.");
  }

  @Test
  void the_mood_lies_right_of_the_colors_on_the_iphone_and_is_explained_the_first_time() {
    openOptions();

    turnToOption(240);
    assertThat(speaker.lastSpoken()).isEqualTo("Stimmung gruselig. " + HOW_TO_CHANGE_MOOD);

    turnToOption(210);
    turnToOption(240);
    assertThat(speaker.lastSpoken()).isEqualTo("Stimmung gruselig.");
  }

  @Test
  void the_options_list_each_way_to_change_the_mood_as_a_separate_phrase() {
    openOptions();

    turnToOption(240);

    assertThat(speaker.phrasesOfLastSpoken())
        .containsExactly(
            "Stimmung gruselig.",
            "Tippe zum Umschalten.",
            "Wische nach links für niedlich,",
            "nach rechts für gruselig.");
  }

  @Test
  void the_mood_lies_right_of_the_colors_on_android() {
    PlayGame android = gameOn(DevicePlatform.ANDROID);
    openOptionsOf(android);

    turnToOptionOf(android, 150);
    turnToOptionOf(android, 210);
    turnToOptionOf(android, 240);
    turnToOptionOf(android, 270);

    assertThat(speaker.lastSpoken()).isEqualTo("Stimmung gruselig. " + HOW_TO_CHANGE_MOOD);
  }

  @Test
  void a_tap_switches_the_mood_to_cute_and_back_and_saves_it() {
    openOptions();
    turnToOption(240);

    touch(game, tap());
    assertThat(speaker.lastSpoken()).isEqualTo("Stimmung niedlich.");
    assertThat(settings.stored().orElseThrow().mood()).isEqualTo(Mood.CUTE);

    touch(game, tap());
    assertThat(speaker.lastSpoken()).isEqualTo("Stimmung gruselig.");
    assertThat(settings.stored().orElseThrow().mood()).isEqualTo(Mood.SCARY);
  }

  @Test
  void swiping_left_makes_the_mood_cute_and_right_scary() {
    openOptions();
    turnToOption(240);

    touch(game, swipeLeft());
    assertThat(speaker.lastSpoken()).isEqualTo("Stimmung niedlich.");
    assertThat(settings.stored().orElseThrow().mood()).isEqualTo(Mood.CUTE);

    touch(game, swipeRight());
    assertThat(speaker.lastSpoken()).isEqualTo("Stimmung gruselig.");
    assertThat(settings.stored().orElseThrow().mood()).isEqualTo(Mood.SCARY);
  }

  @Test
  void swiping_to_the_mood_in_place_changes_nothing() {
    openOptions();
    turnToOption(240);

    touch(game, swipeRight());
    assertThat(speaker.lastSpoken()).isEqualTo("Stimmung gruselig, gruseliger geht nicht.");
    assertThat(settings.stored()).isEmpty();

    touch(game, swipeLeft());
    stage.takePlayed();
    int musicCallsBefore = music.calls().size();

    touch(game, swipeLeft());
    assertThat(speaker.lastSpoken()).isEqualTo("Stimmung niedlich, niedlicher geht nicht.");
    assertThat(music.calls()).hasSize(musicCallsBefore);
    assertThat(stage.takePlayed()).isEmpty();
  }

  @Test
  void switching_the_mood_in_the_main_menu_plays_the_cute_music_at_once() {
    openOptions();
    turnToOption(240);

    touch(game, tap());
    assertThat(music.calls()).containsExactly("play MENU", "stop", "play CUTE");

    touch(game, tap());
    assertThat(music.calls())
        .containsExactly("play MENU", "stop", "play CUTE", "stop", "play MENU");
  }

  @Test
  void switching_the_mood_in_the_pause_changes_the_music_and_keeps_it_muffled() {
    openOptionsFromPause();
    turnToOptionFromPause(240);

    touch(game, tap());

    assertThat(music.calls())
        .containsExactly(
            "play MENU", "play BRIEFING", "play TUTORIAL", "muffle", "stop", "play CUTE");
  }

  @Test
  void the_saved_cute_mood_plays_on_from_the_menu_into_the_round_and_falls_silent_at_death() {
    settings.save(GameSettings.defaults().withMood(Mood.CUTE));

    openMenu();
    assertThat(music.calls()).containsExactly("play CUTE");

    heading.turnTo(FRONT + 60);
    game.onFrame();
    touch(game, tap());
    touch(game, tap());
    assertThat(music.calls()).containsExactly("play CUTE");

    biteToDeath();
    clock.advance(3000);
    game.onFrame();
    assertThat(music.calls()).containsExactly("play CUTE", "stop");

    touch(game, tap());
    assertThat(music.calls()).containsExactly("play CUTE", "stop", "play CUTE");
  }

  @Test
  void the_briefing_hums_until_the_tap_starts_the_level_music() {
    openTutorialBriefing();
    assertThat(music.calls()).containsExactly("play MENU", "play BRIEFING");

    touch(game, tap());
    assertThat(music.calls()).containsExactly("play MENU", "play BRIEFING", "play TUTORIAL");
  }

  @Test
  void the_saved_cute_mood_voices_shots_hits_and_enemies_cutely() {
    settings.save(GameSettings.defaults().withMood(Mood.CUTE));

    startArcade();
    assertThat(stage.takePlayed())
        .extracting(SoundCue::sound)
        .endsWith(Sound.MENU_OPEN, Sound.UNICORN_NEIGH_1, Sound.UNICORN_HOOVES_1);

    touch(game, swipeDown());
    assertThat(stage.takePlayed())
        .extracting(SoundCue::sound)
        .containsExactly(Sound.FAIRY_DUST_SMALL);

    clock.advance(ARCADE_FLIGHT_TIME);
    game.onFrame();
    assertThat(stage.takePlayed()).extracting(SoundCue::sound).contains(Sound.CHILDREN_CHEER);
  }

  @Test
  void the_cute_mood_keeps_the_sources_of_the_enemy_sounds() {
    settings.save(GameSettings.defaults().withMood(Mood.CUTE));

    startArcade();

    assertThat(stage.takePlayed())
        .contains(
            SoundCue.at(Sound.UNICORN_NEIGH_1, ARCADE_SPAWN),
            SoundCue.at(Sound.UNICORN_HOOVES_1, ARCADE_SPAWN));
  }

  @Test
  void the_cute_shotgun_shoots_a_burst_of_fairy_dust() {
    settings.save(GameSettings.defaults().withMood(Mood.CUTE));
    startArcade();
    touch(game, swipeLeft());
    clock.advance(1000);
    game.onFrame();
    stage.takePlayed();

    touch(game, swipeDown());

    assertThat(stage.takePlayed()).extracting(SoundCue::sound).contains(Sound.FAIRY_DUST_BURST);
  }

  @Test
  void the_cute_mood_keeps_the_menu_sounds() {
    settings.save(GameSettings.defaults().withMood(Mood.CUTE));
    openMenu();

    heading.turnTo(FRONT + 30);
    game.onFrame();

    assertThat(stage.takePlayed()).containsExactly(SoundCue.atListener(Sound.MENU_SELECT));
  }

  @Test
  void a_cute_headshot_is_still_felt() {
    settings.save(GameSettings.defaults().withMood(Mood.CUTE));
    startArcade();
    haptics.takeFelt();

    touch(game, swipeDown());
    clock.advance(ARCADE_FLIGHT_TIME);
    game.onFrame();

    assertThat(haptics.takeFelt()).containsExactly(Vibration.HEADSHOT);
  }

  @Test
  void the_cute_effects_preview_the_fairy_dust() {
    settings.save(GameSettings.defaults().withMood(Mood.CUTE));
    openOptions();
    turnToOption(90);

    touch(game, swipeLeft());

    assertThat(stage.previews())
        .containsExactly(new RecordingSoundStage.Preview(Sound.FAIRY_DUST_SMALL, new Volume(90)));
  }

  @Test
  void switching_the_mood_plays_its_sample_after_the_music_and_before_the_announcement() {
    openOptions();
    turnToOption(240);
    stage.takePlayed();
    int spokenBefore = speaker.spoken().size();

    touch(game, tap());
    assertThat(stage.takePlayed()).containsExactly(SoundCue.atListener(Sound.UNICORN_NEIGH_1));
    assertThat(music.lastCall()).isEqualTo("play CUTE");
    assertThat(speaker.spoken()).hasSize(spokenBefore + 1);

    touch(game, swipeRight());
    assertThat(stage.takePlayed()).containsExactly(SoundCue.atListener(Sound.ZOMBIE_MOAN_1));

    touch(game, swipeRight());
    assertThat(stage.takePlayed()).isEmpty();
  }

  @Test
  void a_cute_bite_is_heard_only_as_a_kiss_and_still_felt() {
    settings.save(GameSettings.defaults().withMood(Mood.CUTE));
    startArcade();
    stage.takePlayed();
    haptics.takeFelt();

    playUntilHeard(Sound.UNICORN_KISS);

    assertThat(stage.takePlayed())
        .extracting(SoundCue::sound)
        .contains(Sound.UNICORN_KISS)
        .doesNotContain(Sound.PLAYER_HURT, Sound.ZOMBIE_BITE);
    assertThat(haptics.takeFelt()).containsExactly(Vibration.BITE);
  }

  @Test
  void the_cute_tutorial_places_a_unicorn_in_front() {
    settings.save(GameSettings.defaults().withMood(Mood.CUTE));

    startRound();

    assertThat(speaker.lastSpoken())
        .isEqualTo(
            LevelBriefing.of(new PlayedLevel.Tutorial(), Mood.CUTE, ControlScheme.TOUCH)
                .spoken()
                .text());
  }

  @Test
  void the_cute_status_names_the_wand() {
    settings.save(GameSettings.defaults().withMood(Mood.CUTE));
    startArcade();

    touch(game, swipeUp());

    assertThat(speaker.lastSpoken()).isEqualTo("Zauberstab, 15 von 15 Schuss. 3 von 3 Leben.");
  }

  @Test
  void the_cute_death_cuddles_the_player() {
    settings.save(GameSettings.defaults().withMood(Mood.CUTE));
    startArcade();
    biteToDeath();
    clock.advance(3000);

    game.onFrame();

    assertThat(speaker.lastSpoken())
        .startsWith("Du bist verknuddelt. Neuer Highscore! Keine Gegner");
  }

  @Test
  void the_cute_highscore_counts_unicorns_and_heart_hits() {
    settings.save(GameSettings.defaults().withMood(Mood.CUTE));
    highscores.save(RECORD);

    openHighscore();

    assertThat(speaker.lastSpoken())
        .contains("23 Einhörner in 4 Minuten 12. 80 Schüsse, 60 Treffer, davon 9 Herztreffer.");
  }

  @Test
  void swipe_up_on_the_mood_names_its_state_and_hint() {
    openOptions();
    turnToOption(240);
    touch(game, tap());

    touch(game, swipeUp());

    assertThat(speaker.lastSpoken())
        .isEqualTo("Optionen. Stimmung niedlich. " + HOW_TO_CHANGE_MOOD);
  }

  @Test
  void the_colors_lie_left_of_the_mood_on_the_iphone_and_are_explained_the_first_time() {
    openOptions();

    turnToOption(210);
    assertThat(speaker.lastSpoken()).isEqualTo("Farben normal. " + HOW_TO_CHANGE_COLORS);

    turnToOption(150);
    turnToOption(210);
    assertThat(speaker.lastSpoken()).isEqualTo("Farben normal.");
  }

  @Test
  void the_colors_lie_right_of_the_vibration_on_android() {
    PlayGame android = gameOn(DevicePlatform.ANDROID);
    openOptionsOf(android);

    turnToOptionOf(android, 150);
    turnToOptionOf(android, 210);
    turnToOptionOf(android, 240);

    assertThat(speaker.lastSpoken()).isEqualTo("Farben normal. " + HOW_TO_CHANGE_COLORS);
  }

  @Test
  void a_tap_inverts_the_colors_and_back_and_saves_it() {
    openOptions();
    turnToOption(210);

    touch(game, tap());
    assertThat(speaker.lastSpoken()).isEqualTo("Farben invertiert.");
    assertThat(settings.stored().orElseThrow().colors()).isEqualTo(ColorScheme.INVERTED);
    assertThat(display.lastShown()).isEqualTo(ColorScheme.INVERTED);

    touch(game, tap());
    assertThat(speaker.lastSpoken()).isEqualTo("Farben normal.");
    assertThat(settings.stored().orElseThrow().colors()).isEqualTo(ColorScheme.NORMAL);
    assertThat(display.lastShown()).isEqualTo(ColorScheme.NORMAL);
  }

  @Test
  void swiping_left_inverts_the_colors_and_right_makes_them_normal() {
    openOptions();
    turnToOption(210);

    touch(game, swipeLeft());
    assertThat(speaker.lastSpoken()).isEqualTo("Farben invertiert.");
    assertThat(settings.stored().orElseThrow().colors()).isEqualTo(ColorScheme.INVERTED);
    assertThat(display.lastShown()).isEqualTo(ColorScheme.INVERTED);

    touch(game, swipeRight());
    assertThat(speaker.lastSpoken()).isEqualTo("Farben normal.");
    assertThat(settings.stored().orElseThrow().colors()).isEqualTo(ColorScheme.NORMAL);
    assertThat(display.lastShown()).isEqualTo(ColorScheme.NORMAL);
  }

  @Test
  void swiping_to_the_colors_in_place_changes_nothing() {
    openOptions();
    turnToOption(210);
    stage.takePlayed();
    int shownBefore = display.shown().size();

    touch(game, swipeRight());
    assertThat(speaker.lastSpoken()).isEqualTo("Farben normal, normaler geht nicht.");
    assertThat(settings.stored()).isEmpty();
    assertThat(display.shown()).hasSize(shownBefore);
    assertThat(stage.takePlayed()).isEmpty();

    touch(game, swipeLeft());
    int invertedShown = display.shown().size();
    stage.takePlayed();

    touch(game, swipeLeft());
    assertThat(speaker.lastSpoken()).isEqualTo("Farben invertiert, invertierter geht nicht.");
    assertThat(display.shown()).hasSize(invertedShown);
    assertThat(stage.takePlayed()).isEmpty();
  }

  @Test
  void the_stored_colors_are_shown_when_the_game_begins() {
    settings.save(GameSettings.defaults().withColors(ColorScheme.INVERTED));

    game.begin();

    assertThat(display.lastShown()).isEqualTo(ColorScheme.INVERTED);
  }

  @Test
  void swiping_up_on_the_colors_repeats_the_hint() {
    openOptions();
    turnToOption(210);
    touch(game, tap());

    touch(game, swipeUp());

    assertThat(speaker.lastSpoken())
        .isEqualTo("Optionen. Farben invertiert. " + HOW_TO_CHANGE_COLORS);
  }

  @Test
  void the_aim_assist_lies_right_of_the_music_and_is_explained_the_first_time() {
    openOptions();
    turnToOption(120);

    turnToOption(150);
    assertThat(speaker.lastSpoken())
        .isEqualTo(
            "Zielhilfe aus. Tippe zum Ein- und Ausschalten. Wische nach rechts für mehr, nach"
                + " links für weniger Zielhilfe. Bei Treffer hörst du einen tiefen Ton, sobald dein"
                + " Schuss treffen würde, bei kritisch einen hohen, sobald er kritisch treffen"
                + " würde. Verlässt du das Ziel, folgt jeweils ein zweiter Ton.");

    turnToOption(120);
    turnToOption(150);
    assertThat(speaker.lastSpoken()).isEqualTo("Zielhilfe aus.");
  }

  @Test
  void a_tap_switches_the_aim_assist_on_and_off_each_with_its_own_sample() {
    openOptions();
    turnToOption(150);
    stage.takePlayed();

    touch(game, tap());
    assertThat(speaker.lastSpoken()).isEqualTo("Zielhilfe kritisch.");
    assertThat(storedAimAssist()).isEqualTo(AIM_ASSIST_CRITICAL);
    assertThat(stage.takePlayed()).containsExactly(SoundCue.atListener(Sound.AIM_CRITICAL_ON));

    touch(game, tap());
    assertThat(speaker.lastSpoken()).isEqualTo("Zielhilfe aus.");
    assertThat(storedAimAssist()).isEqualTo(AimAssistSetting.defaults());
    assertThat(stage.takePlayed()).containsExactly(SoundCue.atListener(Sound.AIM_CRITICAL_OFF));
  }

  @Test
  void a_tap_switches_the_aim_assist_off_and_back_on_to_the_chosen_level() {
    settings.save(GameSettings.defaults().withAimAssist(AIM_ASSIST_HIT));
    openOptions();
    turnToOption(150);

    touch(game, tap());
    assertThat(speaker.lastSpoken()).isEqualTo("Zielhilfe aus.");
    assertThat(storedAimAssist()).isEqualTo(new AimAssistSetting(false, AimAssistLevel.HIT));

    touch(game, tap());
    assertThat(speaker.lastSpoken()).isEqualTo("Zielhilfe Treffer.");
    assertThat(storedAimAssist()).isEqualTo(AIM_ASSIST_HIT);
  }

  @Test
  void swiping_right_on_the_aim_assist_raises_it_level_by_level_up_to_its_limit() {
    openOptions();
    turnToOption(150);

    touch(game, swipeRight());
    assertThat(speaker.lastSpoken()).isEqualTo("Zielhilfe kritisch.");
    assertThat(storedAimAssist()).isEqualTo(AIM_ASSIST_CRITICAL);

    touch(game, swipeRight());
    assertThat(speaker.lastSpoken()).isEqualTo("Zielhilfe Treffer.");
    assertThat(storedAimAssist()).isEqualTo(AIM_ASSIST_HIT);

    touch(game, swipeRight());
    assertThat(speaker.lastSpoken()).isEqualTo("Zielhilfe Treffer und kritisch.");
    assertThat(storedAimAssist()).isEqualTo(AIM_ASSIST_HIT_AND_CRITICAL);
    clock.advance(150);
    game.onFrame();
    stage.takePlayed();
    settings.save(GameSettings.defaults());

    touch(game, swipeRight());
    clock.advance(150);
    game.onFrame();
    assertThat(speaker.lastSpoken()).isEqualTo("Zielhilfe Treffer und kritisch, mehr geht nicht.");
    assertThat(storedAimAssist()).isEqualTo(AimAssistSetting.defaults());
    assertThat(withoutEdgeHints(stage.takePlayed())).isEmpty();
  }

  @Test
  void swiping_left_on_the_aim_assist_switched_off_reaches_its_limit() {
    openOptions();
    turnToOption(150);
    stage.takePlayed();

    touch(game, swipeLeft());

    assertThat(speaker.lastSpoken()).isEqualTo("Zielhilfe aus, weniger geht nicht.");
    assertThat(settings.stored()).isEmpty();
    assertThat(stage.takePlayed()).isEmpty();
  }

  @Test
  void swiping_left_on_the_aim_assist_lowers_it_level_by_level_down_to_off() {
    settings.save(GameSettings.defaults().withAimAssist(AIM_ASSIST_HIT_AND_CRITICAL));
    openOptions();
    turnToOption(150);

    touch(game, swipeLeft());
    assertThat(speaker.lastSpoken()).isEqualTo("Zielhilfe Treffer.");
    touch(game, swipeLeft());
    assertThat(speaker.lastSpoken()).isEqualTo("Zielhilfe kritisch.");
    touch(game, swipeLeft());
    assertThat(speaker.lastSpoken()).isEqualTo("Zielhilfe aus.");
    assertThat(storedAimAssist()).isEqualTo(AimAssistSetting.defaults());
  }

  @Test
  void raising_to_hit_and_critical_samples_hit_on_and_critical_on_shortly_after() {
    settings.save(GameSettings.defaults().withAimAssist(AIM_ASSIST_HIT));
    openOptions();
    turnToOption(150);
    stage.takePlayed();

    touch(game, swipeRight());
    assertThat(stage.takePlayed()).containsExactly(SoundCue.atListener(Sound.AIM_HIT_ON));

    clock.advance(149);
    game.onFrame();
    assertThat(stage.takePlayed()).isEmpty();

    clock.advance(1);
    game.onFrame();
    assertThat(stage.takePlayed()).containsExactly(SoundCue.atListener(Sound.AIM_CRITICAL_ON));

    clock.advance(1000);
    game.onFrame();
    assertThat(withoutEdgeHints(stage.takePlayed())).isEmpty();
  }

  @Test
  void switching_off_from_hit_and_critical_samples_critical_off_and_hit_off_shortly_after() {
    settings.save(GameSettings.defaults().withAimAssist(AIM_ASSIST_HIT_AND_CRITICAL));
    openOptions();
    turnToOption(150);
    stage.takePlayed();

    touch(game, tap());
    assertThat(stage.takePlayed()).containsExactly(SoundCue.atListener(Sound.AIM_CRITICAL_OFF));

    clock.advance(150);
    game.onFrame();
    assertThat(stage.takePlayed()).containsExactly(SoundCue.atListener(Sound.AIM_HIT_OFF));
  }

  @Test
  void a_new_change_replaces_the_pending_sample() {
    settings.save(GameSettings.defaults().withAimAssist(AIM_ASSIST_HIT));
    openOptions();
    turnToOption(150);
    touch(game, swipeRight());
    stage.takePlayed();

    touch(game, swipeLeft());
    clock.advance(150);
    game.onFrame();

    assertThat(stage.takePlayed()).containsExactly(SoundCue.atListener(Sound.AIM_HIT_ON));
  }

  @Test
  void leaving_the_options_drops_the_pending_sample() {
    settings.save(GameSettings.defaults().withAimAssist(AIM_ASSIST_HIT));
    openOptions();
    turnToOption(150);
    touch(game, swipeRight());
    turnToOption(0);
    touch(game, tap());
    stage.takePlayed();

    clock.advance(150);
    game.onFrame();
    touch(game, tap());
    clock.advance(150);
    game.onFrame();

    assertThat(stage.takePlayed()).extracting(SoundCue::sound).noneMatch(Sound::isAimAssist);
  }

  @Test
  void the_aim_assist_button_shows_the_level() {
    settings.save(GameSettings.defaults().withAimAssist(AIM_ASSIST_HIT_AND_CRITICAL));
    openOptions();

    turnToOption(150);

    assertThat(display.lastScreen())
        .isEqualTo(optionWith("Zielhilfe", "Treffer und kritisch", BOTH_SIDES));
  }

  private AimAssistSetting storedAimAssist() {
    return settings.stored().orElseThrow().aimAssist();
  }

  @Test
  void the_options_on_android_offer_the_vibration_right_of_the_music() {
    PlayGame android = gameOn(DevicePlatform.ANDROID);
    openOptionsOf(android);

    turnToOptionOf(android, 150);
    turnToOptionOf(android, 210);

    assertThat(speaker.lastSpoken()).isEqualTo("Vibration an. Tippe zum Ein- und Ausschalten.");
    assertThat(haptics.takeFelt()).endsWith(Vibration.MENU_SELECT);
  }

  @Test
  void a_tap_switches_the_vibration_off_and_on_again_with_a_sample() {
    PlayGame android = gameOn(DevicePlatform.ANDROID);
    openOptionsOf(android);
    turnToOptionOf(android, 150);
    turnToOptionOf(android, 210);
    haptics.takeFelt();

    touch(android, tap());
    assertThat(speaker.lastSpoken()).isEqualTo("Vibration aus.");
    assertThat(settings.stored().orElseThrow().vibration()).isFalse();
    assertThat(haptics.takeFelt()).isEmpty();

    turnToOptionOf(android, 150);
    assertThat(haptics.takeFelt()).isEmpty();
    turnToOptionOf(android, 210);

    touch(android, tap());
    assertThat(speaker.lastSpoken()).isEqualTo("Vibration an.");
    assertThat(settings.stored().orElseThrow().vibration()).isTrue();
    assertThat(haptics.takeFelt()).containsExactly(Vibration.MENU_SELECT, Vibration.HIT);
  }

  @Test
  void a_switched_off_vibration_stays_off_after_restarting() {
    settings.save(GameSettings.defaults().withVibrationToggled());

    startArcade();
    biteToDeath();

    assertThat(haptics.takeFelt()).isEmpty();
  }

  @Test
  void the_splash_is_shown_when_the_game_begins() {
    game.begin();

    assertThat(display.lastScreen()).isEqualTo(new SplashScreen());
  }

  @Test
  void opening_the_main_menu_shows_the_title_with_the_story_mode_button() {
    openMenu();

    assertThat(display.lastScreen()).isEqualTo(titleWith("Storymodus", BOTH_SIDES));
  }

  @Test
  void turning_in_the_main_menu_shows_only_the_selected_button() {
    openMenu();

    heading.turnTo(FRONT + 60);
    game.onFrame();
    assertThat(display.lastScreen()).isEqualTo(titleWith("Arcade-Modus", BOTH_SIDES));

    heading.turnTo(FRONT + 120);
    game.onFrame();
    assertThat(display.lastScreen()).isEqualTo(titleWith("Optionen", ONLY_LEFT));
  }

  @Test
  void turning_out_of_the_main_menu_leaves_only_the_title() {
    openMenu();

    heading.turnTo(FRONT - 70);
    game.onFrame();

    assertThat(display.lastScreen()).isEqualTo(new TitleScreen(Optional.empty()));
  }

  @Test
  void returning_to_the_main_menu_shows_the_button_you_face() {
    openOptions();

    touch(game, tap());

    assertThat(display.lastScreen()).isEqualTo(titleWith("Optionen", ONLY_LEFT));
  }

  @Test
  void a_round_shows_the_full_pistol_and_all_lives() {
    startRound();

    assertThat(display.lastScreen()).isEqualTo(roundScreen(WeaponKind.PISTOL, 15, false, 3));
  }

  @Test
  void a_suspended_round_keeps_its_screen() {
    startArcade();
    int screensBefore = display.screens().size();

    game.onHidden();

    assertThat(display.screens()).hasSize(screensBefore);
    assertThat(display.lastScreen()).isEqualTo(roundScreen(WeaponKind.PISTOL, 15, false, 3));
  }

  @Test
  void shooting_shows_one_round_less() {
    startRound();

    touch(game, swipeDown());

    assertThat(display.lastScreen()).isEqualTo(roundScreen(WeaponKind.PISTOL, 14, false, 3));
  }

  @Test
  void switching_the_weapon_shows_the_shotgun() {
    startRound();

    touch(game, swipeLeft());

    assertThat(display.lastScreen()).isEqualTo(roundScreen(WeaponKind.SHOTGUN, 6, false, 3));
  }

  @Test
  void reloading_is_shown_until_the_magazine_is_full() {
    startRound();
    touch(game, swipeDown());

    touch(game, swipeRight());
    assertThat(display.lastScreen()).isEqualTo(roundScreen(WeaponKind.PISTOL, 14, true, 3));

    clock.advance(3100);
    game.onFrame();
    assertThat(display.lastScreen()).isEqualTo(roundScreen(WeaponKind.PISTOL, 15, false, 3));
  }

  @Test
  void a_bite_shows_one_life_less() {
    startArcade();

    playUntilHeard(Sound.PLAYER_HURT);

    assertThat(display.lastScreen()).isEqualTo(roundScreen(WeaponKind.PISTOL, 15, false, 2));
  }

  @Test
  void a_bite_flashes_the_vignette() {
    startArcade();

    playUntilHeard(Sound.PLAYER_HURT);

    assertThat(display.flashes()).containsExactly(Flash.HIT);
  }

  @Test
  void a_bite_flashes_the_vignette_in_the_cute_mood_too() {
    settings.save(GameSettings.defaults().withMood(Mood.CUTE));
    startArcade();

    playUntilHeard(Sound.UNICORN_KISS);

    assertThat(display.flashes()).containsExactly(Flash.HIT);
  }

  @Test
  void the_screen_pulses_with_every_heartbeat() {
    startArcade();
    playUntilHeard(Sound.PLAYER_HURT);
    playUntilHeard(Sound.PLAYER_HURT);
    int flashesBefore = display.flashes().size();
    stage.takePlayed();
    long heartbeatsHeard = 0;

    for (int frame = 0; frame < 16; frame++) {
      clock.advance(ARCADE_FRAME);
      game.onFrame();
      heartbeatsHeard +=
          stage.takePlayed().stream().filter(cue -> cue.sound() == Sound.HEARTBEAT).count();
      assertThat(display.flashes().stream().skip(flashesBefore).count()).isEqualTo(heartbeatsHeard);
    }

    assertThat(display.flashes().stream().skip(flashesBefore))
        .containsExactly(Flash.HEARTBEAT, Flash.HEARTBEAT);
  }

  @Test
  void the_pulse_stops_in_the_pause() {
    startArcade();
    playUntilHeard(Sound.PLAYER_HURT);
    playUntilHeard(Sound.PLAYER_HURT);
    twoFingerTap(game);
    int flashesBefore = display.flashes().size();

    for (int frame = 0; frame < 20; frame++) {
      clock.advance(ARCADE_FRAME);
      game.onFrame();
    }

    assertThat(display.flashes()).hasSize(flashesBefore);
  }

  @Test
  void the_deadly_bite_flashes_death() {
    startArcade();

    biteToDeath();

    assertThat(display.flashes().stream().filter(flash -> flash != Flash.HEARTBEAT))
        .containsExactly(Flash.HIT, Flash.HIT, Flash.DEATH);
  }

  @Test
  void menu_sounds_flash_nothing() {
    openMenu();
    heading.turnTo(FRONT + 90);
    game.onFrame();

    touch(game, tap());

    assertThat(display.flashes()).isEmpty();
  }

  @Test
  void a_pistol_shot_flashes_the_muzzle() {
    startRound();

    touch(game, swipeDown());

    assertThat(display.flashes()).containsExactly(Flash.PISTOL_SHOT);
  }

  @Test
  void a_shotgun_shot_flashes_the_bigger_muzzle() {
    startRound();
    touch(game, swipeLeft());
    clock.advance(500);

    touch(game, swipeDown());

    assertThat(display.flashes()).containsExactly(Flash.SHOTGUN_SHOT);
  }

  @Test
  void a_shot_flashes_the_muzzle_in_the_cute_mood_too() {
    settings.save(GameSettings.defaults().withMood(Mood.CUTE));
    startRound();

    touch(game, swipeDown());

    assertThat(display.flashes()).containsExactly(Flash.PISTOL_SHOT);
  }

  @Test
  void an_empty_magazine_flashes_nothing() {
    startRound();
    heading.turnTo(FRONT + 180);
    touch(game, swipeLeft());
    for (int shot = 0; shot < WeaponKind.SHOTGUN.magazineCapacity(); shot++) {
      clock.advance(3400);
      touch(game, swipeDown());
    }
    int flashesBefore = display.flashes().size();
    stage.takePlayed();

    clock.advance(3400);
    touch(game, swipeDown());

    assertThat(stage.takePlayed()).containsExactly(SoundCue.atListener(Sound.SHOTGUN_EMPTY));
    assertThat(display.flashes()).hasSize(flashesBefore);
  }

  @Test
  void an_unchanged_status_shows_no_new_screen() {
    startArcade();
    int screensBefore = display.screens().size();

    for (int frame = 0; frame < 5; frame++) {
      clock.advance(ARCADE_FRAME);
      game.onFrame();
    }

    assertThat(display.screens()).hasSize(screensBefore);
  }

  @Test
  void the_pause_shows_its_heading_and_the_continue_button() {
    startRound();

    twoFingerTap(game);

    assertThat(pauseMenuShown())
        .isEqualTo(menuWith("Pause", button("Weiter").withEdges(ONLY_RIGHT)));
  }

  @Test
  void turning_in_the_pause_shows_the_selected_button_or_only_the_heading() {
    startRound();
    twoFingerTap(game);

    heading.turnTo(FRONT + 30);
    game.onFrame();
    assertThat(pauseMenuShown())
        .isEqualTo(menuWith("Pause", button("Optionen").withEdges(BOTH_SIDES)));

    heading.turnTo(FRONT + 60);
    game.onFrame();
    assertThat(pauseMenuShown())
        .isEqualTo(menuWith("Pause", button("Hauptmenü").withEdges(ONLY_LEFT)));

    heading.turnTo(FRONT - 40);
    game.onFrame();
    assertThat(pauseMenuShown()).isEqualTo(new MenuScreen("Pause", Optional.empty()));
  }

  @Test
  void returning_to_the_page_shows_the_pause() {
    startArcade();
    game.onHidden();

    game.onVisible();

    assertThat(display.lastScreen())
        .isEqualTo(menuWith("Pause", button("Weiter").withEdges(ONLY_RIGHT)));
  }

  @Test
  void continuing_shows_the_round_again() {
    startRound();
    touch(game, swipeDown());
    touch(game, tap());

    touch(game, tapTop());

    assertThat(display.lastScreen()).isEqualTo(roundScreen(WeaponKind.PISTOL, 14, false, 3));
  }

  @Test
  void the_main_menu_from_the_pause_shows_the_title_with_the_story_mode_button() {
    startRound();
    twoFingerTap(game);
    heading.turnTo(FRONT + 60);
    game.onFrame();

    touch(game, tap());

    assertThat(display.lastScreen()).isEqualTo(titleWith("Storymodus", BOTH_SIDES));
  }

  @Test
  void the_options_show_their_heading_and_back_without_value() {
    openOptions();

    assertThat(display.lastScreen())
        .isEqualTo(menuWith("Optionen", button("Zurück").withEdges(ONLY_RIGHT)));
  }

  @Test
  void the_options_show_the_value_below_the_name() {
    openOptions();

    turnToOption(30);
    assertThat(display.lastScreen()).isEqualTo(optionWith("Sprechtempo", "100 %", BOTH_SIDES));
    turnToOption(60);
    assertThat(display.lastScreen()).isEqualTo(optionWith("Sprachlautstärke", "100 %", BOTH_SIDES));
    turnToOption(90);
    assertThat(display.lastScreen()).isEqualTo(optionWith("Effektlautstärke", "100 %", BOTH_SIDES));
    turnToOption(120);
    assertThat(display.lastScreen()).isEqualTo(optionWith("Musiklautstärke", "50 %", BOTH_SIDES));
    turnToOption(150);
    assertThat(display.lastScreen()).isEqualTo(optionWith("Zielhilfe", "aus", BOTH_SIDES));
    turnToOption(210);
    assertThat(display.lastScreen()).isEqualTo(optionWith("Farben", "normal", BOTH_SIDES));
    turnToOption(240);
    assertThat(display.lastScreen()).isEqualTo(optionWith("Stimmung", "gruselig", ONLY_LEFT));
    turnToOption(270);
    assertThat(display.lastScreen()).isEqualTo(new MenuScreen("Optionen", Optional.empty()));
  }

  @Test
  void the_options_on_android_show_the_vibration() {
    PlayGame android = gameOn(DevicePlatform.ANDROID);
    openOptionsOf(android);

    turnToOptionOf(android, 150);
    turnToOptionOf(android, 210);

    assertThat(display.lastScreen()).isEqualTo(optionWith("Vibration", "an", BOTH_SIDES));
  }

  @Test
  void changing_an_option_updates_the_shown_value() {
    openOptions();

    turnToOption(120);
    touch(game, swipeRight());
    assertThat(display.lastScreen()).isEqualTo(optionWith("Musiklautstärke", "60 %", BOTH_SIDES));
    touch(game, tap());
    assertThat(display.lastScreen()).isEqualTo(optionWith("Musiklautstärke", "aus", BOTH_SIDES));

    turnToOption(210);
    touch(game, tap());
    assertThat(display.lastScreen()).isEqualTo(optionWith("Farben", "invertiert", BOTH_SIDES));

    turnToOption(240);
    touch(game, tap());
    assertThat(display.lastScreen()).isEqualTo(optionWith("Stimmung", "niedlich", ONLY_LEFT));

    turnToOption(150);
    touch(game, tap());
    assertThat(display.lastScreen()).isEqualTo(optionWith("Zielhilfe", "kritisch", BOTH_SIDES));

    turnToOption(30);
    touch(game, swipeRight());
    assertThat(display.lastScreen()).isEqualTo(optionWith("Sprechtempo", "110 %", BOTH_SIDES));
  }

  @Test
  void returning_from_the_options_to_the_pause_shows_the_pause() {
    openOptionsFromPause();

    touch(game, tap());

    assertThat(pauseMenuShown())
        .isEqualTo(menuWith("Pause", button("Optionen").withEdges(BOTH_SIDES)));
  }

  @Test
  void the_highscore_shows_its_heading_and_the_back_button() {
    openHighscore();

    assertThat(display.lastScreen()).isEqualTo(menuWith("Highscore", button("Zurück")));
  }

  @Test
  void turning_out_of_the_highscore_leaves_only_its_heading() {
    openHighscore();

    turnToHighscoreItem(-40);

    assertThat(display.lastScreen()).isEqualTo(new MenuScreen("Highscore", Optional.empty()));
  }

  @Test
  void the_record_is_shown_as_a_table() {
    highscores.save(RECORD);
    openHighscore();

    turnToHighscoreItem(30);

    assertThat(display.lastScreen())
        .isEqualTo(
            new RecordScreen(
                "Highscore",
                List.of(
                    new RecordRow("Gegner", "23"),
                    new RecordRow("Zombies", "23"),
                    new RecordRow("Dauer", "4:12"),
                    new RecordRow("Schüsse", "80"),
                    new RecordRow("Treffer", "60"),
                    new RecordRow("Kopfschüsse", "9"),
                    new RecordRow("Datum", "23.12.2026"))));
  }

  @Test
  void the_record_is_shown_with_cute_names_in_the_cute_mood() {
    settings.save(GameSettings.defaults().withMood(Mood.CUTE));
    highscores.save(RECORD);
    openHighscore();

    turnToHighscoreItem(30);

    assertThat(((RecordScreen) display.lastScreen()).rows())
        .extracting(RecordRow::label)
        .contains("Einhörner", "Herztreffer");
  }

  @Test
  void without_a_record_the_highscore_says_so() {
    openHighscore();

    turnToHighscoreItem(30);

    assertThat(display.lastScreen())
        .isEqualTo(new NoticeScreen("Highscore", "Noch kein Highscore."));
  }

  @Test
  void dying_shows_game_over_with_the_statistics() {
    startArcade();
    biteToDeath();
    assertThat(display.lastScreen()).isEqualTo(roundScreen(WeaponKind.PISTOL, 15, false, 0));

    clock.advance(3000);
    game.onFrame();

    RecordScreen result = (RecordScreen) display.lastScreen();
    assertThat(result.heading()).isEqualTo("Game over");
    assertThat(result.rows())
        .containsExactly(
            new RecordRow("Gegner", "0"),
            new RecordRow("Dauer", "0:34"),
            new RecordRow("Schüsse", "0"),
            new RecordRow("Treffer", "0"),
            new RecordRow("Kopfschüsse", "0"));
  }

  @Test
  void clearing_the_tutorial_shows_tutorial_cleared_with_the_statistics() {
    startRound();

    killFiveZombies();

    RecordScreen result = (RecordScreen) display.lastScreen();
    assertThat(result.heading()).isEqualTo("Tutorial geschafft");
    assertThat(result.rows())
        .startsWith(new RecordRow("Gegner", "5"), new RecordRow("Zombies", "5"))
        .contains(new RecordRow("Schüsse", "5"), new RecordRow("Treffer", "5"));
  }

  @Test
  void game_over_is_shown_in_the_cute_mood_too() {
    settings.save(GameSettings.defaults().withMood(Mood.CUTE));
    startArcade();
    biteToDeath();

    clock.advance(3000);
    game.onFrame();

    RecordScreen result = (RecordScreen) display.lastScreen();
    assertThat(result.heading()).isEqualTo("Game over");
    assertThat(result.rows()).extracting(RecordRow::label).contains("Herztreffer");
  }

  @Test
  void turning_right_in_the_main_menu_slides_the_next_button_in_from_the_right() {
    openMenu();

    heading.turnTo(FRONT + 30);
    game.onFrame();

    assertThat(display.lastScreen()).isEqualTo(titleWith("Zufallsmodus", BOTH_SIDES));
    assertThat(display.lastSlide()).contains(Turn.RIGHT);
  }

  @Test
  void turning_out_and_back_in_slides_the_button_to_the_side_and_back() {
    openMenu();

    heading.turnTo(FRONT - 70);
    game.onFrame();
    assertThat(display.lastSlide()).contains(Turn.LEFT);

    heading.turnTo(FRONT - 44);
    game.onFrame();
    assertThat(display.lastScreen()).isEqualTo(titleWith("Tutorial", ONLY_RIGHT));
    assertThat(display.lastSlide()).contains(Turn.RIGHT);
  }

  @Test
  void opening_and_returning_to_the_main_menu_show_it_without_sliding() {
    openMenu();
    assertThat(display.lastSlide()).isEmpty();

    heading.turnTo(FRONT + 120);
    game.onFrame();
    touch(game, tap());
    touch(game, tap());

    assertThat(display.lastScreen()).isEqualTo(titleWith("Optionen", ONLY_LEFT));
    assertThat(display.lastSlide()).isEmpty();
  }

  @Test
  void turning_in_the_pause_slides_the_buttons() {
    startRound();
    twoFingerTap(game);
    assertThat(display.lastSlide()).isEmpty();

    heading.turnTo(FRONT + 30);
    game.onFrame();
    assertThat(display.lastSlide()).contains(Turn.RIGHT);

    heading.turnTo(FRONT);
    game.onFrame();
    assertThat(display.lastSlide()).contains(Turn.LEFT);
  }

  @Test
  void turning_in_the_options_slides_but_changing_a_value_does_not() {
    openOptions();
    assertThat(display.lastSlide()).isEmpty();

    turnToOption(30);
    assertThat(display.lastSlide()).contains(Turn.RIGHT);

    touch(game, swipeRight());
    assertThat(display.lastScreen()).isEqualTo(optionWith("Sprechtempo", "110 %", BOTH_SIDES));
    assertThat(display.lastSlide()).isEmpty();
  }

  @Test
  void turning_in_the_highscore_slides_the_record_in_and_back_out() {
    highscores.save(RECORD);
    openHighscore();
    assertThat(display.lastSlide()).isEmpty();

    turnToHighscoreItem(30);
    assertThat(display.lastSlide()).contains(Turn.RIGHT);

    turnToHighscoreItem(0);
    assertThat(display.lastSlide()).contains(Turn.LEFT);
  }

  @Test
  void the_main_menu_from_the_pause_plays_the_closing_sound() {
    startRound();
    twoFingerTap(game);
    heading.turnTo(FRONT + 60);
    game.onFrame();
    stage.takePlayed();

    touch(game, tap());

    assertThat(stage.takePlayed()).containsExactly(SoundCue.atListener(Sound.MENU_CLOSE));
  }

  @Test
  void back_from_the_highscore_plays_the_closing_sound() {
    openHighscore();
    stage.takePlayed();

    touch(game, tap());

    assertThat(stage.takePlayed()).containsExactly(SoundCue.atListener(Sound.MENU_CLOSE));
  }

  @Test
  void starting_the_round_from_the_briefing_plays_no_menu_sound() {
    openTutorialBriefing();
    stage.takePlayed();

    touch(game, tap());

    assertThat(stage.takePlayed())
        .extracting(SoundCue::sound)
        .doesNotContain(Sound.MENU_OPEN, Sound.MENU_CLOSE, Sound.MENU_SELECT);
  }

  @Test
  void switching_the_colors_plays_the_select_sound() {
    openOptions();
    turnToOption(210);
    stage.takePlayed();

    touch(game, tap());

    assertThat(stage.takePlayed()).containsExactly(SoundCue.atListener(Sound.MENU_SELECT));
  }

  @Test
  void the_speech_rate_at_its_limit_plays_no_sound() {
    openOptions();
    turnToOption(30);
    for (int step = 0; step < 5; step++) {
      touch(game, swipeLeft());
    }
    stage.takePlayed();

    touch(game, swipeLeft());

    assertThat(stage.takePlayed()).isEmpty();
  }

  @Test
  void a_faster_speech_rate_plays_the_select_sound() {
    openOptions();
    turnToOption(30);
    stage.takePlayed();

    touch(game, swipeRight());

    assertThat(stage.takePlayed()).containsExactly(SoundCue.atListener(Sound.MENU_SELECT));
  }

  @Test
  void the_effects_volume_only_previews_the_shot() {
    openOptions();
    turnToOption(90);
    stage.takePlayed();

    touch(game, swipeLeft());

    assertThat(stage.takePlayed()).isEmpty();
    assertThat(stage.previews()).isNotEmpty();
  }

  @Test
  void a_new_mood_only_plays_its_sample() {
    openOptions();
    turnToOption(240);
    stage.takePlayed();

    touch(game, tap());

    assertThat(stage.takePlayed())
        .extracting(SoundCue::sound)
        .containsExactly(Sound.UNICORN_NEIGH_1);
  }

  @Test
  void the_pause_in_the_tutorial_shows_the_map_centered_on_the_player_at_zoom_five() {
    startRound();

    twoFingerTap(game);

    MapPicture picture = shownMap().picture();
    assertThat(picture.player()).isEqualTo(stage.listener());
    assertThat(picture.view().center()).isEqualTo(stage.listener());
    assertThat(picture.view().tilesAcross()).isEqualTo(5);
    assertThat(shownMap().button()).contains(button("Weiter").withEdges(ONLY_RIGHT));
  }

  @Test
  void the_map_keeps_the_facing_of_the_moment_the_round_was_paused() {
    startRound();
    heading.turnTo(FRONT + 50);
    game.onFrame();

    twoFingerTap(game);
    assertThat(shownMap().picture().facing().degrees()).isCloseTo(50, within(1e-9));

    heading.turnTo(FRONT + 80);
    game.onFrame();
    assertThat(display.lastSlide()).contains(Turn.RIGHT);
    assertThat(shownMap().button()).contains(button("Optionen").withEdges(BOTH_SIDES));
    assertThat(shownMap().picture().facing().degrees()).isCloseTo(50, within(1e-9));
  }

  @Test
  void the_pause_in_the_arcade_shows_no_map() {
    startArcade();

    twoFingerTap(game);

    assertThat(display.lastScreen())
        .isEqualTo(menuWith("Pause", button("Weiter").withEdges(ONLY_RIGHT)));
  }

  @Test
  void the_pause_after_returning_to_the_page_shows_the_map() {
    startRound();
    game.onHidden();

    game.onVisible();

    assertThat(display.lastScreen()).isInstanceOf(MapScreen.class);
  }

  @Test
  void back_from_the_options_shows_the_map_again() {
    openOptionsFromPause();

    touch(game, tap());

    assertThat(display.lastScreen()).isInstanceOf(MapScreen.class);
  }

  @Test
  void dragging_on_the_map_pans_the_view() {
    startRound();
    twoFingerTap(game);
    Position player = stage.listener();

    game.onFingerDown(0, new TouchSample(200, 300, 0), SCREEN_WITH_MAP);
    game.onFingerMoved(0, new TouchSample(250, 300, 50), SCREEN_WITH_MAP);

    assertThat(display.redrawn().getLast().view().center().rightMeters())
        .isLessThan(player.rightMeters());
  }

  @Test
  void a_quick_drag_up_on_the_map_announces_nothing() {
    startRound();
    twoFingerTap(game);
    int spokenBefore = speaker.spoken().size();

    game.onFingerDown(0, new TouchSample(200, 450, 0), SCREEN_WITH_MAP);
    game.onFingerMoved(0, new TouchSample(200, 350, 100), SCREEN_WITH_MAP);
    game.onFingerUp(0, new TouchSample(200, 280, 150), SCREEN_WITH_MAP);

    assertThat(speaker.spoken()).hasSize(spokenBefore);
  }

  @Test
  void a_swipe_up_beside_the_map_announces_the_pause() {
    startRound();
    twoFingerTap(game);
    int spokenBefore = speaker.spoken().size();

    game.onFingerDown(0, new TouchSample(200, 750, 0), SCREEN_WITH_MAP);
    game.onFingerUp(0, new TouchSample(200, 610, 150), SCREEN_WITH_MAP);

    assertThat(speaker.spoken()).hasSize(spokenBefore + 1);
    assertThat(speaker.lastSpoken()).startsWith("Pause.");
  }

  @Test
  void spreading_two_fingers_zooms_in_with_a_sound() {
    startRound();
    twoFingerTap(game);
    stage.takePlayed();

    spreadOnTheMap();

    assertThat(stage.takePlayed()).containsExactly(SoundCue.atListener(Sound.MAP_ZOOM_IN));
    assertThat(display.redrawn().getLast().view().tilesAcross()).isEqualTo(3);
  }

  @Test
  void the_zoom_is_kept_for_later_pauses_and_rounds_while_the_map_centers_on_the_player() {
    startRound();
    twoFingerTap(game);
    spreadOnTheMap();
    continueFromThePause();

    twoFingerTap(game);
    assertThat(shownMap().picture().view()).isEqualTo(new MapView(3, stage.listener()));

    heading.turnTo(FRONT + 60);
    game.onFrame();
    touch(game, tap());
    heading.turnTo(FRONT + 30);
    game.onFrame();
    touch(game, tap());
    touch(game, tap());
    twoFingerTap(game);
    assertThat(shownMap().picture().view()).isEqualTo(new MapView(3, stage.listener()));
  }

  @Test
  void a_tap_on_the_map_confirms_continue() {
    startRound();
    twoFingerTap(game);

    game.onFingerDown(0, new TouchSample(200, 300, 0), SCREEN_WITH_MAP);
    game.onFingerUp(0, new TouchSample(200, 300, 100), SCREEN_WITH_MAP);

    assertThat(speaker.lastSpoken()).isEqualTo("Weiter.");
    assertThat(display.lastScreen()).isInstanceOf(RoundScreen.class);
  }

  @Test
  void dragging_in_the_arcade_pause_does_nothing() {
    startArcade();
    twoFingerTap(game);

    game.onFingerDown(0, new TouchSample(200, 300, 0), SCREEN_WITH_MAP);
    game.onFingerMoved(0, new TouchSample(250, 300, 50), SCREEN_WITH_MAP);
    game.onFingerMoved(1, new TouchSample(250, 300, 50), SCREEN_WITH_MAP);

    assertThat(display.redrawn()).isEmpty();
  }

  @Test
  void a_two_finger_tap_in_the_tutorial_pause_describes_the_surroundings() {
    startRound();
    twoFingerTap(game);

    twoFingerTap(game);

    assertThat(speaker.lastSpoken()).startsWith("Du schaust nach Norden. Wand Norden");
  }

  @Test
  void the_surroundings_name_relative_directions_once_chosen_in_the_options() {
    openOptionsFromPause();
    turnToOptionFromPause(180);
    assertThat(speaker.lastSpoken()).startsWith("Richtungen Himmelsrichtungen.");
    stage.takePlayed();

    touch(game, swipeLeft());
    assertThat(speaker.lastSpoken()).isEqualTo("Richtungen relativ.");
    assertThat(stage.takePlayed()).containsExactly(SoundCue.atListener(Sound.MENU_SELECT));
    touch(game, swipeLeft());
    assertThat(speaker.lastSpoken()).isEqualTo("Richtungen relativ, weiter links geht nicht.");
    assertThat(settings.stored().orElseThrow().directions()).isEqualTo(DirectionStyle.RELATIVE);

    turnToOptionFromPause(0);
    touch(game, tap());
    twoFingerTap(game);

    assertThat(speaker.lastSpoken()).startsWith("Du schaust nach Norden. Wand vorne");
  }

  @Test
  void the_saved_directions_are_restored_after_a_restart() {
    settings.save(GameSettings.defaults().withDirections(DirectionStyle.RELATIVE));
    startRound();
    twoFingerTap(game);

    twoFingerTap(game);

    assertThat(speaker.lastSpoken()).contains("Wand vorne");
  }

  @Test
  void the_pause_with_a_map_explains_how_to_describe_the_surroundings() {
    startRound();

    twoFingerTap(game);
    assertThat(speaker.lastSpoken())
        .isEqualTo(
            "Pause. Dreh dich, um zu wählen, tippe zum Bestätigen, nach oben wischen wiederholt,"
                + " mit zwei Fingern tippen beschreibt die Umgebung. Weiter.");

    touch(game, swipeUp());
    assertThat(speaker.lastSpoken())
        .startsWith(
            "Pause. Weiter. Dreh dich, um zu wählen, tippe zum Bestätigen, mit zwei Fingern"
                + " tippen beschreibt die Umgebung.");
  }

  @Test
  void the_arcade_pause_explains_no_surroundings() {
    startArcade();

    twoFingerTap(game);
    assertThat(speaker.lastSpoken()).isEqualTo(PAUSED);

    touch(game, swipeUp());
    assertThat(speaker.lastSpoken()).doesNotContain("Umgebung");
  }

  private void spreadOnTheMap() {
    game.onFingerDown(0, new TouchSample(150, 300, 0), SCREEN_WITH_MAP);
    game.onFingerDown(1, new TouchSample(250, 300, 10), SCREEN_WITH_MAP);
    game.onFingerMoved(1, new TouchSample(350, 300, 300), SCREEN_WITH_MAP);
    game.onFingerUp(1, new TouchSample(350, 300, 400), SCREEN_WITH_MAP);
    game.onFingerUp(0, new TouchSample(150, 300, 410), SCREEN_WITH_MAP);
  }

  private MenuScreen pauseMenuShown() {
    MapScreen shown = shownMap();
    return new MenuScreen(shown.heading(), shown.button());
  }

  private MapScreen shownMap() {
    return (MapScreen) display.lastScreen();
  }

  private static List<SoundCue> withoutEdgeHints(List<SoundCue> played) {
    return played.stream().filter(cue -> !Sound.MENU_EDGES.contains(cue.sound())).toList();
  }

  private static Button button(String label) {
    return new Button(label, Optional.empty());
  }

  private static TitleScreen titleWith(String label, MenuEdges edges) {
    return new TitleScreen(Optional.of(button(label).withEdges(edges)));
  }

  private static RoundScreen roundScreen(
      WeaponKind kind, int rounds, boolean reloading, int lives) {
    return new RoundScreen(
        new PlayerStatus(new WeaponStatus(kind, rounds, reloading), new PlayerHealth(lives)));
  }

  private static RoundScreen storyScreen(int rounds, int reserve, int lives, int medikits) {
    return new RoundScreen(
        new PlayerStatus(
            new WeaponStatus(WeaponKind.PISTOL, rounds, false, Optional.of(reserve)),
            new PlayerHealth(lives),
            medikits));
  }

  private static MenuScreen menuWith(String heading, Button button) {
    return new MenuScreen(heading, Optional.of(button));
  }

  private static MenuScreen optionWith(String name, String value, MenuEdges edges) {
    return menuWith("Optionen", new Button(name, Optional.of(value)).withEdges(edges));
  }

  private void openOptionsOf(PlayGame android) {
    android.begin();
    heading.turnTo(FRONT);
    touch(android, tap());
    heading.turnTo(FRONT + 120);
    android.onFrame();
    touch(android, tap());
  }

  private void turnToOptionOf(PlayGame android, double degreesFromOptionsFront) {
    clock.advance(100);
    heading.turnTo(FRONT + 120 + degreesFromOptionsFront);
    android.onFrame();
  }

  private void openOptions() {
    openMenu();
    heading.turnTo(FRONT + 120);
    game.onFrame();
    stage.takePlayed();
    touch(game, tap());
  }

  private void turnToOption(double degreesFromOptionsFront) {
    heading.turnTo(FRONT + 120 + degreesFromOptionsFront);
    game.onFrame();
  }

  private void openOptionsFromPause() {
    startRound();
    twoFingerTap(game);
    heading.turnTo(FRONT + 30);
    game.onFrame();
    stage.takePlayed();
    touch(game, tap());
  }

  private void turnToOptionFromPause(double degreesFromOptionsFront) {
    heading.turnTo(FRONT + 30 + degreesFromOptionsFront);
    game.onFrame();
  }

  private void continueFromThePause() {
    heading.turnTo(FRONT);
    game.onFrame();
    touch(game, tap());
  }

  private void openHighscore() {
    openMenu();
    heading.turnTo(FRONT + 90);
    game.onFrame();
    stage.takePlayed();
    touch(game, tap());
  }

  private void turnToHighscoreItem(double degreesFromHighscoreFront) {
    heading.turnTo(FRONT + 90 + degreesFromHighscoreFront);
    game.onFrame();
  }

  private void startArcade() {
    openMenu();
    heading.turnTo(FRONT + 60);
    game.onFrame();
    touch(game, tap());
    touch(game, tap());
  }

  private void biteToDeath() {
    playUntilHeard(Sound.PLAYER_DEATH, Sound.CHILDREN_AWW);
  }

  private long playUntilHeard(Sound... awaited) {
    for (int frame = 1; frame <= MOST_ARCADE_FRAMES; frame++) {
      stage.takePlayed();
      clock.advance(ARCADE_FRAME);
      game.onFrame();
      if (Arrays.stream(awaited).anyMatch(stage::hasPlayed)) {
        return frame * ARCADE_FRAME;
      }
    }
    throw new AssertionError(Arrays.toString(awaited) + " never played");
  }

  private void openMenu() {
    game.begin();
    heading.turnTo(FRONT);
    touch(game, tap());
  }

  private void startRound() {
    openTutorialBriefing();
    touch(game, tap());
  }

  private void openTutorialBriefing() {
    openMenuWithTheTutorialAhead();
    touch(game, tap());
  }

  private void openMenuWithTheTutorialAhead() {
    game.begin();
    heading.turnTo(FRONT + 30);
    touch(game, tap());
    heading.turnTo(FRONT);
    game.onFrame();
  }

  private void killFiveZombies() {
    killFourZombies();
    clock.advance(5000);
    game.onFrame();
    shootAndLetTheBulletLand(TUTORIAL_FLIGHT_TIMES[4]);
  }

  private void killFourZombies() {
    shootAndLetTheBulletLand();
    for (int kill = 1; kill < 4; kill++) {
      clock.advance(5000);
      game.onFrame();
      shootAndLetTheBulletLand(TUTORIAL_FLIGHT_TIMES[kill]);
    }
  }

  private void shootAndLetTheBulletLand() {
    shootAndLetTheBulletLand(FLIGHT_TIME);
  }

  private void shootAndLetTheBulletLand(long flightTime) {
    touch(game, swipeDown());
    clock.advance(flightTime);
    game.onFrame();
  }

  private static void touch(PlayGame game, TouchTrace trace) {
    game.onFingerDown(0, trace.start(), SCREEN);
    game.onFingerUp(0, trace.end(), SCREEN);
  }

  private static void twoFingerTap(PlayGame game) {
    game.onFingerDown(0, new TouchSample(150, 400, 0), SCREEN);
    game.onFingerDown(1, new TouchSample(250, 400, 50), SCREEN);
    game.onFingerUp(1, new TouchSample(250, 400, 150), SCREEN);
    game.onFingerUp(0, new TouchSample(150, 400, 160), SCREEN);
  }

  private static void twoFingerSwipeUp(PlayGame game) {
    game.onFingerDown(0, new TouchSample(150, 500, 0), SCREEN);
    game.onFingerDown(1, new TouchSample(250, 500, 20), SCREEN);
    game.onFingerUp(0, new TouchSample(150, 300, 200), SCREEN);
    game.onFingerUp(1, new TouchSample(250, 300, 220), SCREEN);
  }

  private static void releaseTopEdge(PlayGame game) {
    game.onFingerUp(0, TOP_EDGE_RELEASED, SCREEN);
  }

  private static TouchTrace tap() {
    return move(0, 0);
  }

  private static TouchTrace tapBottom() {
    return new TouchTrace(new TouchSample(200, 700, 0), new TouchSample(200, 700, 200));
  }

  private static TouchTrace tapTop() {
    return new TouchTrace(new TouchSample(200, 100, 0), new TouchSample(200, 100, 200));
  }

  private static TouchTrace swipeDown() {
    return move(0, 150);
  }

  private static TouchTrace swipeUp() {
    return move(0, -150);
  }

  private static TouchTrace swipeRight() {
    return move(150, 0);
  }

  private static TouchTrace swipeLeft() {
    return move(-150, 0);
  }

  private static TouchTrace diagonal() {
    return move(100, 100);
  }

  private static TouchTrace move(double rightward, double downward) {
    return new TouchTrace(
        new TouchSample(200, 400, 0), new TouchSample(200 + rightward, 400 + downward, 200));
  }

  private static final String STORY_STARTED =
      LevelBriefing.of(
              new PlayedLevel.Story(StoryLevel.ONE, StoryArrival.NEW_GAME),
              Mood.SCARY,
              ControlScheme.TOUCH)
          .spoken()
          .text();
  private static final TouchSample TOP_EDGE = new TouchSample(200, 100, 0);
  private static final TouchSample TOP_EDGE_RELEASED = new TouchSample(200, 100, 60_000);
  private static final TouchSample MIDDLE = new TouchSample(200, 400, 0);
  private static final TouchSample BOTTOM_EDGE = new TouchSample(200, 700, 0);
  private static final Position STORY_START = new Position(7.5, 9.5);

  @Test
  void a_tap_on_the_story_mode_starts_level_one_with_the_arcade_music() {
    startStory();

    assertThat(speaker.lastSpoken()).isEqualTo(STORY_STARTED);
    assertThat(music.calls()).containsExactly("play MENU", "play BRIEFING", "play ARCADE");
    assertThat(stage.listener()).isEqualTo(STORY_START);
  }

  @Test
  void level_one_starts_facing_south() {
    startStory();

    assertThat(stage.heading().direction().degrees()).isCloseTo(180, within(1e-9));
    game.onFingerDown(0, TOP_EDGE, SCREEN);
    walkFrames(10);
    assertThat(stage.listener().aheadMeters())
        .isCloseTo(STORY_START.aheadMeters() - 1, within(1e-9));
  }

  @Test
  void level_one_still_faces_south_after_the_pause() {
    startStory();
    twoFingerTap(game);

    continueFromThePause();
    game.onFingerDown(0, TOP_EDGE, SCREEN);
    walkFrames(10);

    assertThat(stage.heading().direction().degrees()).isCloseTo(180, within(1e-9));
    assertThat(stage.listener().aheadMeters())
        .isCloseTo(STORY_START.aheadMeters() - 1, within(1e-9));
  }

  @Test
  void retry_of_level_one_faces_south_again() {
    startStory();
    walkOutOfTheApartment();
    walkFacing(0, 6000);
    biteToDeath();
    clock.advance(5000);
    game.onFrame();

    touch(game, tap());

    assertThat(stage.listener()).isEqualTo(STORY_START);
    assertThat(stage.heading().direction().degrees()).isCloseTo(180, within(1e-9));
  }

  @Test
  void holding_the_top_edge_walks_and_the_listener_follows() {
    startStory();

    game.onFingerDown(0, TOP_EDGE, SCREEN);
    walkFrames(10);

    assertThat(stage.listener().aheadMeters()).isCloseTo(8.5, within(1e-9));

    walkFrames(30);

    assertThat(stage.hums()).isNotEmpty();
  }

  @Test
  void releasing_the_top_edge_stops_without_a_gesture() {
    startStory();
    game.onFingerDown(0, TOP_EDGE, SCREEN);
    walkFrames(5);

    game.onFingerUp(0, new TouchSample(200, 250, 300), SCREEN);
    Position stopped = stage.listener();
    walkFrames(5);

    assertThat(stage.listener()).isEqualTo(stopped);
    assertThat(stage.takePlayed()).extracting(SoundCue::sound).doesNotContain(Sound.PISTOL_SHOT);
  }

  @Test
  void holding_the_bottom_edge_walks_backward_at_half_the_pace() {
    startStory();
    heading.turnTo(FRONT + 180);
    game.onFrame();

    game.onFingerDown(0, BOTTOM_EDGE, SCREEN);
    walkFrames(10);

    assertThat(stage.listener().aheadMeters()).isCloseTo(9.0, within(1e-9));
    assertThat(stage.listener().rightMeters()).isCloseTo(7.5, within(1e-9));
  }

  @Test
  void releasing_the_bottom_edge_stops_walking_backward() {
    startStory();
    heading.turnTo(FRONT + 180);
    game.onFrame();
    game.onFingerDown(0, BOTTOM_EDGE, SCREEN);
    walkFrames(5);

    game.onFingerUp(0, new TouchSample(200, 700, 60_000), SCREEN);
    Position stopped = stage.listener();
    walkFrames(5);

    assertThat(stopped).isNotEqualTo(STORY_START);
    assertThat(stage.listener()).isEqualTo(stopped);
  }

  @Test
  void holding_the_bottom_edge_in_the_arcade_neither_walks_nor_pauses() {
    startArcade();
    String spokenAtStart = speaker.lastSpoken();

    game.onFingerDown(0, BOTTOM_EDGE, SCREEN);
    clock.advance(1000);
    game.onFrame();
    game.onFingerUp(0, new TouchSample(200, 700, 1000), SCREEN);

    assertThat(stage.listener()).isEqualTo(new Position(10, 10));
    assertThat(speaker.lastSpoken()).isEqualTo(spokenAtStart);
    assertThat(music.calls()).doesNotContain("muffle");
  }

  @Test
  void a_touch_in_the_middle_does_not_walk_and_still_makes_its_gesture() {
    startStory();

    game.onFingerDown(0, MIDDLE, SCREEN);
    walkFrames(5);
    game.onFingerUp(0, new TouchSample(200, 550, 200), SCREEN);

    assertThat(stage.listener()).isEqualTo(STORY_START);
    assertThat(stage.takePlayed()).extracting(SoundCue::sound).contains(Sound.PISTOL_SHOT);
  }

  @Test
  void a_second_finger_that_does_not_tap_stops_walking_without_a_gesture_or_pause() {
    startStory();
    game.onFingerDown(0, TOP_EDGE, SCREEN);
    walkFrames(2);
    stage.takePlayed();

    game.onFingerDown(1, new TouchSample(200, 400, 300), SCREEN);
    Position stopped = stage.listener();
    walkFrames(5);
    game.onFingerUp(1, new TouchSample(200, 550, 500), SCREEN);
    releaseTopEdge(game);
    walkFrames(5);

    assertThat(stage.listener()).isEqualTo(stopped);
    assertThat(stage.takePlayed())
        .extracting(SoundCue::sound)
        .doesNotContain(Sound.PISTOL_SHOT, Sound.MENU_OPEN);
  }

  @Test
  void a_two_finger_tap_while_walking_stops_and_pauses() {
    startStory();
    game.onFingerDown(0, TOP_EDGE, SCREEN);
    walkFrames(2);

    game.onFingerDown(1, new TouchSample(200, 400, 300), SCREEN);
    Position stopped = stage.listener();
    game.onFingerUp(1, new TouchSample(200, 400, 400), SCREEN);
    releaseTopEdge(game);

    assertThat(speaker.lastSpoken()).isEqualTo(PAUSED_WITH_MAP);
    continueFromThePause();
    walkFrames(5);
    assertThat(stage.listener()).isEqualTo(stopped);
  }

  @Test
  void the_top_edge_does_not_walk_in_the_tutorial_or_the_arcade() {
    startRound();
    game.onFingerDown(0, TOP_EDGE, SCREEN);
    walkFrames(10);
    releaseTopEdge(game);
    assertThat(stage.listener()).isEqualTo(new Position(1.5, 0.5));

    PlayGame arcadeGame = gameOn(DevicePlatform.IPHONE);
    arcadeGame.begin();
    heading.turnTo(FRONT);
    touch(arcadeGame, tap());
    heading.turnTo(FRONT + 60);
    arcadeGame.onFrame();
    touch(arcadeGame, tap());
    touch(arcadeGame, tap());
    arcadeGame.onFingerDown(0, TOP_EDGE, SCREEN);
    clock.advance(1000);
    arcadeGame.onFrame();
    assertThat(stage.listener()).isEqualTo(new Position(10, 10));
  }

  @Test
  void hiding_the_page_stops_walking_and_silences_the_walls() {
    startStory();
    game.onFingerDown(0, TOP_EDGE, SCREEN);
    walkFrames(5);

    game.onHidden();
    releaseTopEdge(game);
    assertThat(stage.hums()).isEmpty();
    game.onVisible();
    continueFromThePause();
    Position resumed = stage.listener();
    walkFrames(5);

    assertThat(stage.listener()).isEqualTo(resumed);
    assertThat(stage.hums()).isNotEmpty();
  }

  @Test
  void the_walls_fall_silent_in_the_pause() {
    startStory();
    walkFrames(1);
    assertThat(stage.hums()).isNotEmpty();

    twoFingerTap(game);

    assertThat(stage.hums()).isEmpty();
  }

  @Test
  void the_wall_behind_the_start_casts_its_shade_once_faced() {
    startStory();
    walkFrames(1);
    int shadesFacingTheRoom = display.shades().size();

    heading.turnTo(FRONT + 180);
    walkFrames(1);

    assertThat(display.shades()).hasSizeGreaterThan(shadesFacingTheRoom);
  }

  @Test
  void the_wall_shades_vanish_in_the_pause() {
    startStory();
    heading.turnTo(FRONT + 180);
    walkFrames(1);
    assertThat(display.shades()).isNotEmpty();

    twoFingerTap(game);

    assertThat(display.shades()).isEmpty();
  }

  @Test
  void the_arcade_casts_no_wall_shades() {
    startArcade();
    walkFrames(1);

    assertThat(display.shades()).isEmpty();
  }

  @Test
  void a_neon_tube_in_sight_flashes_once_its_flicker_is_due() {
    startStory();
    walkFrames(35);
    assertThat(display.flickers()).isEmpty();

    walkFrames(10);

    assertThat(display.flickers()).isNotEmpty();
  }

  @Test
  void a_neon_tube_behind_a_wall_does_not_flash() {
    Position tubeInSightThroughTheDoor = new Position(7.5, 8.5);
    startStory();
    walkOutOfTheApartment();
    walkFacing(0, 2000);
    heading.turnTo(FRONT + 180);
    stage.takePlayed();
    int flashedBefore = display.flickers().size();

    walkFrames(50);

    List<SoundCue> flickers =
        stage.takePlayed().stream()
            .filter(cue -> Sound.NEON_FLICKERS.contains(cue.sound()))
            .toList();
    long flickersInSight =
        flickers.stream()
            .filter(cue -> cue.source().orElseThrow().equals(tubeInSightThroughTheDoor))
            .count();
    assertThat(flickers).anyMatch(SoundCue::muffled);
    assertThat(flickersInSight).isPositive();
    assertThat(display.flickers()).hasSize(flashedBefore + (int) flickersInSight);
  }

  @Test
  void the_windows_in_sight_glow_where_the_player_faces_them() {
    startStory();
    walkFrames(1);
    List<WindowGlow> facingFront = display.glows();

    heading.turnTo(FRONT + 180);
    walkFrames(1);

    assertThat(facingFront).isNotEmpty();
    assertThat(display.glows()).isNotEmpty().isNotEqualTo(facingFront);
  }

  @Test
  void the_window_light_goes_out_in_the_pause() {
    startStory();
    walkFrames(1);
    assertThat(display.glows()).isNotEmpty();

    twoFingerTap(game);

    assertThat(display.glows()).isEmpty();
  }

  @Test
  void the_arcade_has_no_window_light() {
    startArcade();
    walkFrames(1);

    assertThat(display.glows()).isEmpty();
  }

  @Test
  void the_stage_hears_the_room_ambience_every_frame_in_the_story_mode() {
    startStory();
    walkFrames(1);

    assertThat(stage.ambience()).isNotEmpty();

    game.onFingerDown(0, TOP_EDGE, SCREEN);
    walkFrames(20);

    assertThat(stage.ambience()).isNotEmpty().isNotEqualTo(storyAmbienceAt(STORY_START));
  }

  @Test
  void the_room_ambience_falls_silent_in_the_pause_and_returns_on_continuing() {
    startStory();
    walkFrames(1);

    twoFingerTap(game);
    assertThat(stage.ambience()).isEmpty();
    continueFromThePause();
    walkFrames(1);

    assertThat(stage.ambience()).isNotEmpty();
  }

  @Test
  void hiding_the_page_silences_the_room_ambience() {
    startStory();
    walkFrames(1);

    game.onHidden();

    assertThat(stage.ambience()).isEmpty();
  }

  @Test
  void the_room_ambience_falls_silent_at_the_end_of_the_level() {
    startStory();
    walkOutOfTheApartment();
    walkFacing(0, 6000);
    shootUntilHeard(90, Sound.ZOMBIE_DEATH, Sound.UNICORN_SNORT);
    walkFacing(90, 9000);
    walkFacing(180, 1000);

    assertThat(stage.ambience()).isEmpty();
  }

  @Test
  void the_arcade_has_no_room_ambience() {
    startArcade();
    clock.advance(100);
    game.onFrame();

    assertThat(stage.ambience()).isEmpty();
  }

  private static List<AmbientSound> storyAmbienceAt(Position listener) {
    return Arena.storyLevelOne().ambienceAround(listener);
  }

  @Test
  void swipe_up_in_the_story_mode_tells_only_the_status() {
    startStory();

    touch(game, swipeUp());

    assertThat(speaker.lastSpoken())
        .isEqualTo("Pistole, 15 von 15 Schuss, 0 im Vorrat. 3 von 3 Leben.");
  }

  @Test
  void reaching_the_exit_hums_on_the_result_and_saves_no_highscore() {
    startStory();
    walkOutOfTheApartment();
    walkFacing(0, 6000);
    shootUntilHeard(90, Sound.ZOMBIE_DEATH, Sound.UNICORN_SNORT);
    walkFacing(90, 9000);
    walkFacing(180, 1000);

    assertThat(music.calls())
        .containsExactly("play MENU", "play BRIEFING", "play ARCADE", "stop", "play BRIEFING");
    assertThat(display.lastScreen()).isInstanceOf(RecordScreen.class);
    assertThat(((RecordScreen) display.lastScreen()).heading()).isEqualTo("Level geschafft");
    assertThat(speaker.lastSpoken()).startsWith("Level 1 geschafft. 1 Zombie in ");
    assertThat(highscores.load()).isEmpty();
    assertThat(stage.hums()).isEmpty();
  }

  @Test
  void after_level_one_a_tap_starts_level_two_with_the_arcade_music() {
    startStory();
    finishLevelOne();

    assertThat(speaker.lastSpoken())
        .startsWith("Level 1 geschafft. ")
        .endsWith("Tippe, um Level 2 zu starten.");
    String result = speaker.lastSpoken();
    touch(game, swipeUp());
    assertThat(speaker.lastSpoken()).isEqualTo(result);

    heading.turnTo(FRONT + 120);
    touch(game, tap());
    assertThat(display.lastScreen())
        .isEqualTo(
            LevelBriefing.of(
                    new PlayedLevel.Story(StoryLevel.TWO, StoryArrival.REACHED),
                    Mood.SCARY,
                    ControlScheme.TOUCH)
                .shownAt(SpeechRate.NORMAL));
    touch(game, tap());

    assertThat(speaker.lastSpoken()).isEqualTo(LEVEL_TWO_STARTED);
    assertThat(music.calls())
        .containsExactly(
            "play MENU", "play BRIEFING", "play ARCADE", "stop", "play BRIEFING", "play ARCADE");
    assertThat(stage.listener()).isEqualTo(LEVEL_TWO_START);
    assertThat(display.lastScreen()).isInstanceOf(RoundScreen.class);
    assertThat(stage.heading().direction().degrees()).isCloseTo(180, within(1e-9));
  }

  @Test
  void after_level_two_a_tap_shows_level_three_as_reached() {
    startStory();
    finishLevelOne();
    startLevelTwo();

    walkAlong(LEVEL_TWO_ROUTE);

    assertThat(((RecordScreen) display.lastScreen()).heading()).isEqualTo("Level geschafft");
    assertThat(speaker.lastSpoken())
        .startsWith("Level 2 geschafft. ")
        .endsWith("Tippe, um Level 3 zu starten.");
    assertThat(highscores.load()).isEmpty();

    heading.turnTo(FRONT + 120);
    touch(game, tap());
    assertThat(display.lastScreen())
        .isEqualTo(
            LevelBriefing.of(
                    new PlayedLevel.Story(StoryLevel.THREE, StoryArrival.REACHED),
                    Mood.SCARY,
                    ControlScheme.TOUCH)
                .shownAt(SpeechRate.NORMAL));
  }

  @Test
  void a_death_in_level_two_leads_to_the_main_menu_after_a_tap() {
    startStory();
    finishLevelOne();
    startLevelTwo();
    walkAlong(LEVEL_TWO_ROUTE.subList(0, 4));

    biteToDeath();
    clock.advance(5000);
    game.onFrame();

    assertThat(speaker.lastSpoken()).startsWith("Du bist tot. ");
    turnRightOfTheResultFront();
    touch(game, tap());
    assertThat(speaker.lastSpoken()).isEqualTo(MENU_OPENED);
  }

  @Test
  void retry_restarts_the_same_story_level_with_the_loadout_from_its_start() {
    startStory();
    finishLevelOneWithSixRoundsAndOneBiteLeft();
    startLevelTwo();
    touch(game, swipeDown());
    walkAlong(LEVEL_TWO_ROUTE);
    while (!(display.lastScreen() instanceof RecordScreen)) {
      walkFrames(1);
    }
    assertThat(speaker.lastSpoken()).endsWith(RESULT_MENU_OPENED);
    int spokenBefore = speaker.spoken().size();

    touch(game, tap());

    assertThat(display.lastScreen()).isEqualTo(storyScreen(6, 0, 1, 0));
    assertThat(stage.listener()).isEqualTo(LEVEL_TWO_START);
    assertThat(music.lastCall()).isEqualTo("play ARCADE");
    assertThat(speaker.spoken()).hasSize(spokenBefore);
  }

  @Test
  void retry_after_a_story_level_without_a_successor_replays_it() {
    walkToTheSafe();
    crackTheSafe();
    walkFrames(1);
    walkTo(SAFE_TEST_EXIT);
    while (!(display.lastScreen() instanceof RecordScreen)) {
      walkFrames(1);
    }
    assertThat(speaker.lastSpoken()).endsWith(RESULT_MENU_OPENED);

    touch(game, tap());

    assertThat(display.lastScreen()).isInstanceOf(RoundScreen.class);
    assertThat(stage.listener()).isEqualTo(new Position(0.5, 0.5));
    touch(game, swipeUp());
    assertThat(speaker.lastSpoken()).isEqualTo("Pistole, 15 von 15 Schuss. 3 von 3 Leben.");
  }

  @Test
  void the_story_mode_opens_the_story_menu_with_the_new_game_in_front() {
    openMenu();
    stage.takePlayed();

    touch(game, tap());

    assertThat(speaker.lastSpoken())
        .isEqualTo("Storymodus. Dreh dich, um zu wählen, tippe zum Bestätigen. Neues Spiel");
    assertThat(display.lastScreen())
        .isEqualTo(menuWith("Storymodus", button("Neues Spiel").withEdges(BOTH_SIDES)));
    assertThat(stage.takePlayed()).containsExactly(SoundCue.atListener(Sound.MENU_OPEN));
  }

  @Test
  void turning_right_in_the_story_menu_selects_loading_and_left_back() {
    openStoryMenu();

    heading.turnTo(FRONT + 30);
    game.onFrame();
    assertThat(speaker.lastSpoken()).isEqualTo("Spiel laden");
    assertThat(display.lastScreen())
        .isEqualTo(menuWith("Storymodus", button("Spiel laden").withEdges(ONLY_LEFT)));

    heading.turnTo(FRONT - 30);
    game.onFrame();
    assertThat(speaker.lastSpoken()).isEqualTo("Zurück");
    assertThat(display.lastScreen())
        .isEqualTo(menuWith("Storymodus", button("Zurück").withEdges(ONLY_RIGHT)));
  }

  @Test
  void swipe_up_in_the_story_menu_describes_it() {
    openStoryMenu();

    touch(game, swipeUp());

    assertThat(speaker.lastSpoken())
        .isEqualTo("Storymodus. Neues Spiel. Dreh dich, um zu wählen, tippe zum Bestätigen.");
  }

  @Test
  void back_in_the_story_menu_returns_to_the_main_menu() {
    openStoryMenu();
    heading.turnTo(FRONT - 30);
    game.onFrame();
    stage.takePlayed();

    touch(game, tap());

    assertThat(speaker.lastSpoken()).startsWith("Hauptmenü.");
    assertThat(display.lastScreen()).isInstanceOf(TitleScreen.class);
    assertThat(stage.takePlayed()).containsExactly(SoundCue.atListener(Sound.MENU_CLOSE));
    heading.turnTo(FRONT);
    game.onFrame();
    assertThat(speaker.lastSpoken()).isEqualTo("Storymodus");
  }

  @Test
  void loading_opens_the_password_entry() {
    openPasswordEntry();

    assertThat(speaker.lastSpoken())
        .isEqualTo("Passwort eingeben. Wische vier Richtungen. Tippe, um abzubrechen.");
    assertThat(display.lastScreen()).isEqualTo(new NoticeScreen("Passwort eingeben", "_ _ _ _"));
  }

  @Test
  void each_swipe_is_confirmed_spoken_and_shown_as_an_arrow() {
    openPasswordEntry();
    stage.takePlayed();

    touch(game, swipeLeft());
    assertThat(stage.takePlayed()).containsExactly(SoundCue.atListener(Sound.MENU_SELECT));
    assertThat(speaker.lastSpoken()).isEqualTo("links");
    assertThat(display.lastScreen()).isEqualTo(new NoticeScreen("Passwort eingeben", "← _ _ _"));

    touch(game, swipeUp());
    assertThat(speaker.lastSpoken()).isEqualTo("oben");
    touch(game, swipeDown());
    assertThat(speaker.lastSpoken()).isEqualTo("unten");
    assertThat(display.lastScreen()).isEqualTo(new NoticeScreen("Passwort eingeben", "← ↑ ↓ _"));
  }

  @Test
  void left_up_right_right_loads_level_two_with_a_fresh_loadout() {
    openPasswordEntry();
    stage.takePlayed();

    enterLevelTwoPassword();

    LevelBriefing loaded =
        LevelBriefing.of(
            new PlayedLevel.Story(StoryLevel.TWO, StoryArrival.LOADED),
            Mood.SCARY,
            ControlScheme.TOUCH);
    assertThat(stage.takePlayed()).endsWith(SoundCue.atListener(Sound.MENU_OPEN));
    assertThat(display.lastScreen()).isEqualTo(loaded.shownAt(SpeechRate.NORMAL));
    assertThat(speaker.lastSpoken()).isEqualTo(loaded.spoken().text());
    assertThat(speaker.lastSpoken()).doesNotContain("mitgenommen");

    touch(game, tap());

    assertThat(display.lastScreen()).isEqualTo(storyScreen(15, 30, 3, 1));
    assertThat(stage.listener()).isEqualTo(LEVEL_TWO_START);
  }

  @Test
  void a_wrong_password_is_rejected_and_the_entry_starts_again() {
    openPasswordEntry();
    touch(game, swipeDown());
    touch(game, swipeDown());
    touch(game, swipeDown());
    stage.takePlayed();

    touch(game, swipeDown());

    assertThat(stage.takePlayed())
        .containsExactly(
            SoundCue.atListener(Sound.MENU_SELECT), SoundCue.atListener(Sound.MENU_UNSELECT));
    assertThat(speaker.lastSpoken()).isEqualTo("Falsches Passwort.");
    assertThat(display.lastScreen()).isEqualTo(new NoticeScreen("Passwort eingeben", "_ _ _ _"));

    enterLevelTwoPassword();
    assertThat(display.lastScreen()).isInstanceOf(BriefingScreen.class);
  }

  @Test
  void a_tap_in_the_password_entry_returns_to_the_story_menu() {
    openPasswordEntry();
    touch(game, swipeLeft());
    stage.takePlayed();

    touch(game, tap());

    assertThat(stage.takePlayed()).containsExactly(SoundCue.atListener(Sound.MENU_CLOSE));
    assertThat(speaker.lastSpoken()).isEqualTo("Storymodus. Spiel laden");
    assertThat(display.lastScreen())
        .isEqualTo(menuWith("Storymodus", button("Spiel laden").withEdges(ONLY_LEFT)));

    touch(game, tap());
    assertThat(display.lastScreen()).isEqualTo(new NoticeScreen("Passwort eingeben", "_ _ _ _"));
  }

  @Test
  void retry_after_a_death_in_a_loaded_level_starts_it_with_a_fresh_loadout() {
    openPasswordEntry();
    enterLevelTwoPassword();
    heading.turnTo(FRONT);
    touch(game, tap());
    walkAlong(LEVEL_TWO_ROUTE.subList(0, 4));
    biteToDeath();
    clock.advance(5000);
    game.onFrame();
    assertThat(speaker.lastSpoken()).startsWith("Du bist tot. ");

    touch(game, tap());

    assertThat(display.lastScreen()).isEqualTo(storyScreen(15, 30, 3, 1));
    assertThat(stage.listener()).isEqualTo(LEVEL_TWO_START);
  }

  private void openStoryMenu() {
    openMenu();
    touch(game, tap());
  }

  private void openPasswordEntry() {
    openStoryMenu();
    heading.turnTo(FRONT + 30);
    game.onFrame();
    touch(game, tap());
  }

  private void enterLevelTwoPassword() {
    touch(game, swipeLeft());
    touch(game, swipeUp());
    touch(game, swipeRight());
    touch(game, swipeRight());
  }

  private void turnRightOfTheResultFront() {
    heading.turnTo(heading.currentFacing().degrees() + 30);
    game.onFrame();
  }

  @Test
  void leaving_level_two_through_the_pause_ends_the_story() {
    startStory();
    finishLevelOne();
    startLevelTwo();

    twoFingerTap(game);
    heading.turnTo(FRONT + 60);
    game.onFrame();
    touch(game, tap());
    assertThat(speaker.lastSpoken()).isEqualTo(MENU_OPENED);

    touch(game, tap());
    touch(game, tap());
    assertThat(speaker.lastSpoken()).isEqualTo(STORY_STARTED);
  }

  private static final String LEVEL_TWO_STARTED =
      LevelBriefing.of(
              new PlayedLevel.Story(StoryLevel.TWO, StoryArrival.REACHED),
              Mood.SCARY,
              ControlScheme.TOUCH)
          .spoken()
          .text();
  private static final Position LEVEL_TWO_START = new Position(1.5, 2.5);

  @Test
  void level_two_starts_with_the_weapon_magazine_and_health_left_at_the_end_of_level_one() {
    startStory();
    finishLevelOneWithSixRoundsAndOneBiteLeft();
    stage.takePlayed();

    startLevelTwo();

    assertThat(speaker.lastSpoken()).isEqualTo(LEVEL_TWO_STARTED);
    assertThat(display.lastScreen()).isEqualTo(storyScreen(6, 0, 1, 0));
    assertThat(stage.takePlayed()).extracting(SoundCue::sound).contains(Sound.HEARTBEAT);
    touch(game, swipeUp());
    assertThat(speaker.lastSpoken())
        .endsWith("Pistole, 6 von 15 Schuss, 0 im Vorrat. 1 von 3 Leben.");
  }

  @Test
  void a_new_story_from_the_main_menu_starts_with_the_full_loadout_after_losses() {
    startStory();
    finishLevelOneWithSixRoundsAndOneBiteLeft();
    startLevelTwo();

    twoFingerTap(game);
    heading.turnTo(FRONT + 60);
    game.onFrame();
    touch(game, tap());
    touch(game, tap());
    touch(game, tap());
    touch(game, tap());

    assertThat(speaker.lastSpoken()).isEqualTo(STORY_STARTED);
    assertThat(display.lastScreen()).isEqualTo(storyScreen(15, 0, 3, 0));
  }

  private void finishLevelOneWithSixRoundsAndOneBiteLeft() {
    walkOutOfTheApartment();
    walkFacing(0, 6000);
    playUntilHeard(Sound.PLAYER_HURT);
    playUntilHeard(Sound.PLAYER_HURT);
    shootUntilHeard(90, Sound.ZOMBIE_DEATH, Sound.UNICORN_SNORT);
    while (!display.lastScreen().equals(storyScreen(6, 0, 1, 0))) {
      touch(game, swipeDown());
      walkFrames(1);
    }
    walkFacing(90, 9000);
    walkFacing(180, 1000);
    assertThat(speaker.lastSpoken()).endsWith("Tippe, um Level 2 zu starten.");
  }

  private void startLevelTwo() {
    heading.turnTo(FRONT);
    touch(game, tap());
    touch(game, tap());
  }

  private void walkAlong(List<Position> route) {
    route.forEach(this::walkTo);
  }

  private static final List<Position> LEVEL_TWO_ROUTE =
      List.of(
          new Position(1.5, 0.5),
          new Position(9.5, 0.5),
          new Position(9.5, 4.5),
          new Position(8.5, 4.5),
          new Position(8.5, 9.5),
          new Position(9.5, 9.5),
          new Position(9.5, 12.5),
          new Position(3.5, 12.5),
          new Position(3.5, 11.5));

  private void walkTo(Position target) {
    game.onFingerDown(0, TOP_EDGE, SCREEN);
    for (int frame = 0; frame < 300; frame++) {
      Position here = stage.listener();
      if (here.distanceTo(target).meters() < 0.1 || display.lastScreen() instanceof RecordScreen) {
        break;
      }
      double turnInTheWorld =
          here.bearingTo(target).degrees() - stage.heading().direction().degrees();
      heading.turnTo(heading.currentFacing().degrees() + turnInTheWorld);
      walkFrames(1);
    }
    releaseTopEdge(game);
  }

  private void finishLevelOne() {
    walkOutOfTheApartment();
    walkFacing(0, 6000);
    shootUntilHeard(90, Sound.ZOMBIE_DEATH, Sound.UNICORN_SNORT);
    walkFacing(90, 9000);
    walkFacing(180, 1000);
  }

  private void walkOutOfTheApartment() {
    walkFacing(0, 3000);
    walkFacing(-90, 1000);
  }

  private void startStory() {
    openMenu();
    touch(game, tap());
    touch(game, tap());
    touch(game, tap());
  }

  private void walkFrames(int frames) {
    for (int frame = 0; frame < frames; frame++) {
      clock.advance(100);
      game.onFrame();
    }
  }

  private void walkFacing(double degreesFromFront, long millis) {
    heading.turnTo(FRONT + degreesFromFront);
    game.onFrame();
    game.onFingerDown(0, TOP_EDGE, SCREEN);
    walkFrames((int) (millis / 100));
    releaseTopEdge(game);
  }

  private void shootUntilHeard(double degreesFromFront, Sound... awaited) {
    heading.turnTo(FRONT + degreesFromFront);
    for (int shot = 0; shot < 15; shot++) {
      stage.takePlayed();
      touch(game, swipeDown());
      walkFrames(10);
      if (Arrays.stream(awaited).anyMatch(stage::hasPlayed)) {
        return;
      }
    }
    throw new AssertionError(Arrays.toString(awaited) + " never played");
  }

  private static final Position SAFE_SPOT = new Position(0.5, 2.5);
  private static final Position SAFE_TEST_EXIT = new Position(4.5, 2.5);
  private static final String SAFE_INTRODUCTION =
      "Ein Tresor. Dreh mit zwei Fingern am Rad. Wechsle die Richtung, um eine Zahl"
          + " festzulegen. Bleib auf der dritten Zahl stehen, um ihn zu öffnen. Wische nach"
          + " unten, um zu gehen.";

  @Test
  void down_down_up_up_loads_the_safe_test_level() {
    openPasswordEntry();

    enterSafeTestPassword();

    LevelBriefing loaded =
        LevelBriefing.of(
            new PlayedLevel.Story(StoryLevel.SAFE_TEST, StoryArrival.LOADED),
            Mood.SCARY,
            ControlScheme.TOUCH);
    assertThat(display.lastScreen()).isEqualTo(loaded.shownAt(SpeechRate.NORMAL));
    touch(game, tap());
    assertThat(display.lastScreen()).isInstanceOf(RoundScreen.class);
  }

  @Test
  void stepping_onto_the_safe_opens_its_dial_and_halts_the_round() {
    startSafeTest();
    stage.takePlayed();

    walkTo(SAFE_SPOT);

    assertThat(display.lastScreen()).isEqualTo(new SafeView("Tresor", new Angle(0), 0));
    assertThat(speaker.lastSpoken()).isEqualTo(SAFE_INTRODUCTION);
    stage.takePlayed();
    walkFrames(50);
    assertThat(stage.takePlayed()).extracting(SoundCue::sound).doesNotContain(Sound.EXIT_PING);
  }

  @Test
  void turning_two_fingers_turns_the_dial_one_number_per_six_degrees() {
    walkToTheSafe();
    stage.takePlayed();
    haptics.takeFelt();

    turnTheDial(18);

    assertThat(stage.takePlayed())
        .extracting(SoundCue::sound)
        .containsExactly(Sound.SAFE_TICK, Sound.SAFE_TICK, Sound.SAFE_CLUNK);
    assertThat(haptics.takeFelt()).containsExactly(Vibration.SAFE_CLUNK);
    assertThat(display.lastScreen()).isEqualTo(new SafeView("Tresor", new Angle(27), 0));
  }

  @Test
  void the_cracked_safe_announces_its_key_and_the_round_goes_on_once_that_is_spoken() {
    walkToTheSafe();
    speaker.speaking(true);

    crackTheSafe();

    assertThat(stage.takePlayed()).extracting(SoundCue::sound).contains(Sound.SAFE_OPEN);
    assertThat(speaker.lastSpoken()).isEqualTo("Der Tresor ist offen. Darin liegt ein Schlüssel.");
    walkFrames(5);
    assertThat(display.lastScreen()).isInstanceOf(SafeView.class);

    speaker.speaking(false);
    walkFrames(1);

    assertThat(display.lastScreen()).isInstanceOf(RoundScreen.class);
    walkFrames(30);
    assertThat(stage.takePlayed())
        .filteredOn(cue -> cue.sound() == Sound.EXIT_PING)
        .extracting(SoundCue::source)
        .contains(Optional.of(SAFE_TEST_EXIT));
  }

  @Test
  void swiping_down_leaves_the_safe_and_its_set_numbers_are_lost() {
    walkToTheSafe();
    turnTheDial(18);
    turnTheDial(-12);
    stage.takePlayed();

    touch(game, swipeDown());

    assertThat(stage.takePlayed()).startsWith(SoundCue.atListener(Sound.MENU_CLOSE));
    assertThat(display.lastScreen()).isInstanceOf(RoundScreen.class);
    walkTo(new Position(0.5, 1.5));
    walkTo(SAFE_SPOT);
    assertThat(display.lastScreen()).isEqualTo(new SafeView("Tresor", new Angle(0), 0));
  }

  @Test
  void swiping_up_at_the_safe_tells_which_number_is_next() {
    walkToTheSafe();
    turnTheDial(18);
    turnTheDial(-12);

    touch(game, swipeUp());

    assertThat(speaker.lastSpoken())
        .startsWith("Tresor. Zahl 2 von 3. Dreh mit zwei Fingern am Rad.");
  }

  @Test
  void a_pause_from_the_safe_returns_to_the_safe() {
    walkToTheSafe();
    turnTheDial(18);

    twoFingerTap(game);
    assertThat(display.lastScreen()).isInstanceOf(MapScreen.class);
    continueFromThePause();

    assertThat(speaker.lastSpoken()).isEqualTo("Tresor.");
    assertThat(display.lastScreen()).isEqualTo(new SafeView("Tresor", new Angle(27), 0));
  }

  @Test
  void the_exit_only_ends_the_safe_test_once_the_safe_is_open() {
    walkToTheSafe();
    touch(game, swipeDown());
    walkTo(SAFE_TEST_EXIT);
    assertThat(display.lastScreen()).isInstanceOf(RoundScreen.class);

    walkTo(new Position(4.5, 0.5));
    walkTo(new Position(0.5, 0.5));
    walkTo(SAFE_SPOT);
    crackTheSafe();
    walkFrames(1);
    walkTo(SAFE_TEST_EXIT);
    while (!(display.lastScreen() instanceof RecordScreen)) {
      walkFrames(1);
    }

    assertThat(speaker.spoken()).anyMatch(text -> text.startsWith("Testlevel geschafft."));
  }

  private void startSafeTest() {
    openPasswordEntry();
    enterSafeTestPassword();
    heading.turnTo(FRONT);
    touch(game, tap());
  }

  private void enterSafeTestPassword() {
    touch(game, swipeDown());
    touch(game, swipeDown());
    touch(game, swipeUp());
    touch(game, swipeUp());
  }

  private void walkToTheSafe() {
    startSafeTest();
    walkTo(SAFE_SPOT);
    assertThat(display.lastScreen()).isInstanceOf(SafeView.class);
  }

  private void crackTheSafe() {
    turnTheDial(18);
    turnTheDial(-222);
    turnTheDial(18);
    walkFrames(10);
  }

  private void turnTheDial(double degrees) {
    double radius = 150;
    double centerX = 200;
    double centerY = 400;
    game.onFingerDown(0, new TouchSample(centerX - radius, centerY, 0), SCREEN);
    game.onFingerDown(1, new TouchSample(centerX + radius, centerY, 10), SCREEN);
    double step = Math.signum(degrees) * 6;
    for (int turned = 1; turned <= Math.round(Math.abs(degrees) / 6); turned++) {
      double radians = Math.toRadians(turned * step);
      game.onFingerMoved(
          1,
          new TouchSample(
              centerX - radius + 2 * radius * Math.cos(radians),
              centerY + 2 * radius * Math.sin(radians),
              10 + turned * 20L),
          SCREEN);
    }
    game.onFingerUp(1, new TouchSample(centerX, centerY, 5000), SCREEN);
    game.onFingerUp(0, new TouchSample(centerX - radius, centerY, 5010), SCREEN);
  }

  private static final Position FIELD_ONE = new Position(1.5, 0.5);
  private static final Position HINT_FIELD = new Position(2.5, 0.5);
  private static final Position FIELD_TEST_CORNER = new Position(4.5, 0.5);
  private static final Position FIELD_THREE_CENTER = new Position(4, 4.5);
  private static final Position FIELD_TEST_EXIT = new Position(0.5, 4.5);
  private static final String SCARY_FIELD_ONE =
      "Der Boden unter mir knarzt. Irgendwo weiter vorn muss der Weg hinausführen. Ich folge"
          + " dem Piepen.";
  private static final String CUTE_FIELD_ONE =
      "Unter meinen Füßen knistert Glitzer. Irgendwo weiter vorn muss der Weg hinausführen."
          + " Ich folge dem Piepen.";
  private static final String SCARY_HINT =
      "Hier zieht es eiskalt durch eine Ritze. Ich sollte nicht stehen bleiben.";

  @Test
  void left_left_right_right_loads_the_field_test() {
    openPasswordEntry();

    enterFieldTestPassword();

    assertThat(display.lastScreen())
        .isEqualTo(
            LevelBriefing.of(
                    new PlayedLevel.Story(StoryLevel.FIELD_TEST, StoryArrival.LOADED),
                    Mood.SCARY,
                    ControlScheme.TOUCH)
                .shownAt(SpeechRate.NORMAL));
  }

  @Test
  void stepping_onto_the_first_field_speaks_it_and_the_next_field_pings_once_it_is_spoken() {
    startFieldTest();
    walkFrames(30);
    assertThat(pingsFrom(stage.takePlayed())).isEmpty();
    speaker.speaking(true);

    walkTo(FIELD_ONE);

    assertThat(speaker.lastSpoken()).isEqualTo(SCARY_FIELD_ONE);
    walkFrames(40);
    assertThat(pingsFrom(stage.takePlayed())).isEmpty();
    speaker.speaking(false);
    walkFrames(2);
    assertThat(pingsFrom(stage.takePlayed())).containsExactly(Optional.of(FIELD_THREE_CENTER));
  }

  @Test
  void the_cute_mood_speaks_the_cute_field_text() {
    settings.save(GameSettings.defaults().withMood(Mood.CUTE));
    startFieldTest();

    walkTo(FIELD_ONE);

    assertThat(speaker.spoken()).contains(CUTE_FIELD_ONE);
  }

  @Test
  void after_the_pinging_field_the_exit_pings() {
    startFieldTest();
    walkTo(FIELD_TEST_CORNER);
    walkTo(new Position(4.5, 4.2));
    walkFrames(1);
    stage.takePlayed();

    walkFrames(31);

    assertThat(pingsFrom(stage.takePlayed())).contains(Optional.of(FIELD_TEST_EXIT));
  }

  @Test
  void the_hint_field_repeats_ten_seconds_after_it_was_spoken() {
    startFieldTest();
    speaker.speaking(true);
    walkTo(HINT_FIELD);
    assertThat(speaker.lastSpoken()).isEqualTo(SCARY_HINT);
    int spokenBefore = speaker.spoken().size();
    walkFrames(50);
    speaker.speaking(false);
    walkFrames(1);

    walkFrames(99);
    assertThat(speaker.spoken()).hasSize(spokenBefore);
    walkFrames(1);

    assertThat(speaker.spoken()).hasSize(spokenBefore + 1);
    assertThat(speaker.lastSpoken()).isEqualTo(SCARY_HINT);
  }

  @Test
  void swiping_down_in_the_pause_repeats_the_last_field_text() {
    startFieldTest();
    walkTo(FIELD_ONE);
    pauseFacingTheFront();

    touch(game, swipeDown());

    assertThat(speaker.lastSpoken()).isEqualTo(SCARY_FIELD_ONE);
  }

  @Test
  void the_repeated_hint_follows_the_mood_chosen_meanwhile() {
    startFieldTest();
    walkTo(FIELD_ONE);
    pauseFacingTheFront();
    heading.turnTo(FRONT + 30);
    game.onFrame();
    touch(game, tap());
    heading.turnTo(FRONT + 30 + 240);
    game.onFrame();
    touch(game, tap());
    heading.turnTo(FRONT + 30 + 120);
    game.onFrame();
    heading.turnTo(FRONT + 30);
    game.onFrame();
    touch(game, tap());

    touch(game, swipeDown());

    assertThat(speaker.lastSpoken()).isEqualTo(CUTE_FIELD_ONE);
  }

  @Test
  void without_a_field_spoken_in_this_round_there_is_no_hint_yet() {
    startFieldTest();
    pauseFacingTheFront();

    touch(game, swipeDown());

    assertThat(speaker.lastSpoken()).isEqualTo("Noch kein Hinweis.");
  }

  @Test
  void a_new_round_forgets_the_last_hint() {
    startFieldTest();
    walkTo(FIELD_ONE);
    pauseFacingTheFront();
    heading.turnTo(FRONT + 60);
    game.onFrame();
    touch(game, tap());
    heading.turnTo(FRONT);
    game.onFrame();
    touch(game, tap());
    heading.turnTo(FRONT + 30);
    game.onFrame();
    touch(game, tap());
    enterFieldTestPassword();
    heading.turnTo(FRONT);
    touch(game, tap());
    pauseFacingTheFront();

    touch(game, swipeDown());

    assertThat(speaker.lastSpoken()).isEqualTo("Noch kein Hinweis.");
  }

  @Test
  void the_pause_of_a_story_level_names_the_hint_gesture() {
    startFieldTest();
    pauseFacingTheFront();

    touch(game, swipeUp());

    assertThat(speaker.lastSpoken()).contains("Wische nach unten für den letzten Hinweis.");
  }

  @Test
  void the_pause_outside_the_story_keeps_quiet_about_hints() {
    startRound();
    twoFingerTap(game);

    touch(game, swipeUp());

    assertThat(speaker.lastSpoken()).doesNotContain("Hinweis");
  }

  @Test
  void swiping_down_in_the_pause_of_the_tutorial_finds_no_hint() {
    startRound();
    twoFingerTap(game);

    touch(game, swipeDown());

    assertThat(speaker.lastSpoken()).isEqualTo("Noch kein Hinweis.");
  }

  private void startFieldTest() {
    openPasswordEntry();
    enterFieldTestPassword();
    heading.turnTo(FRONT);
    touch(game, tap());
    stage.takePlayed();
  }

  private void enterFieldTestPassword() {
    touch(game, swipeLeft());
    touch(game, swipeLeft());
    touch(game, swipeRight());
    touch(game, swipeRight());
  }

  private void pauseFacingTheFront() {
    heading.turnTo(FRONT);
    game.onFrame();
    twoFingerTap(game);
  }

  private static List<Optional<Position>> pingsFrom(List<SoundCue> played) {
    return played.stream()
        .filter(cue -> cue.sound() == Sound.EXIT_PING)
        .map(SoundCue::source)
        .toList();
  }

  @Test
  void swiping_up_before_an_obstacle_speaks_about_it_and_amid_the_room_tells_the_status() {
    startObstacleTest();

    walkTo(new Position(2.5, 1.65));
    heading.turnTo(FRONT);
    game.onFrame();
    touch(game, swipeUp());
    assertThat(speaker.lastSpoken()).isEqualTo("Eine Kiste.");

    walkTo(new Position(2.5, 0.8));
    heading.turnTo(FRONT);
    game.onFrame();
    touch(game, swipeUp());
    assertThat(speaker.lastSpoken()).startsWith("Pistole,");
  }

  @Test
  void swiping_up_before_a_window_speaks_about_the_rain() {
    startObstacleTest();

    walkTo(new Position(6.65, 0.5));
    heading.turnTo(FRONT + 90);
    game.onFrame();
    touch(game, swipeUp());

    assertThat(speaker.lastSpoken()).isEqualTo("Ein Fenster. Es regnet stark.");
  }

  private void startObstacleTest() {
    openPasswordEntry();
    touch(game, swipeUp());
    touch(game, swipeUp());
    touch(game, swipeDown());
    touch(game, swipeDown());
    heading.turnTo(FRONT);
    touch(game, tap());
    stage.takePlayed();
  }

  @Test
  void a_new_story_carries_only_the_pistol() {
    startStory();
    stage.takePlayed();

    touch(game, swipeLeft());

    assertThat(speaker.lastSpoken()).isEqualTo("Ich habe nur die Pistole.");
    assertThat(stage.takePlayed()).extracting(SoundCue::sound).doesNotContain(Sound.SHOTGUN_SWITCH);
    assertThat(display.lastScreen()).isEqualTo(storyScreen(15, 0, 3, 0));
  }

  @Test
  void reloading_with_an_empty_reserve_only_clicks() {
    startStory();
    heading.turnTo(FRONT + 90);
    for (int shot = 0; shot < 15; shot++) {
      touch(game, swipeDown());
    }
    stage.takePlayed();

    touch(game, swipeRight());

    assertThat(stage.takePlayed()).containsExactly(SoundCue.atListener(Sound.PISTOL_EMPTY));
    assertThat(display.lastScreen()).isEqualTo(storyScreen(0, 0, 3, 0));
    touch(game, swipeUp());
    assertThat(speaker.lastSpoken())
        .isEqualTo("Pistole, 0 von 15 Schuss, 0 im Vorrat. 3 von 3 Leben.");
  }

  private static final Position BEFORE_THE_WARDROBE = new Position(6.4, 7.5);
  private static final Position BEFORE_THE_KITCHEN_CUPBOARD = new Position(7.5, 6.4);

  @Test
  void the_wardrobe_in_level_one_holds_pistol_rounds_heard_once_the_text_is_spoken() {
    startStory();
    walkTo(BEFORE_THE_WARDROBE);
    heading.turnTo(FRONT + 90);
    walkFrames(1);
    stage.takePlayed();

    touch(game, swipeUp());
    speaker.speaking(true);
    walkFrames(1);

    assertThat(speaker.lastSpoken())
        .isEqualTo(
            "Mein Schrank. Im obersten Fach liegt die Schachtel mit 30 Pistolenkugeln, die ich"
                + " für Notfälle aufbewahrt habe.");
    assertThat(stage.takePlayed())
        .extracting(SoundCue::sound)
        .doesNotContain(Sound.PICKUP_PISTOL_ROUNDS);

    speaker.speaking(false);
    walkFrames(1);

    assertThat(stage.takePlayed()).contains(SoundCue.atListener(Sound.PICKUP_PISTOL_ROUNDS));
    assertThat(display.lastScreen()).isEqualTo(storyScreen(15, 30, 3, 0));

    touch(game, swipeUp());
    walkFrames(1);

    assertThat(speaker.lastSpoken()).isEqualTo("Mein Schrank. Nur noch Kleidung.");
    assertThat(stage.takePlayed())
        .extracting(SoundCue::sound)
        .doesNotContain(Sound.PICKUP_PISTOL_ROUNDS);
  }

  @Test
  void a_medikit_from_the_kitchen_cupboard_heals_a_bite() {
    startStory();
    Position start = stage.listener();
    walkTo(BEFORE_THE_KITCHEN_CUPBOARD);
    heading.turnTo(FRONT);
    walkFrames(1);
    touch(game, swipeUp());
    walkFrames(1);

    twoFingerSwipeUp(game);
    assertThat(speaker.lastSpoken()).isEqualTo("Ich bin unverletzt.");

    walkTo(start);
    walkOutOfTheApartment();
    walkFacing(0, 6000);
    playUntilHeard(Sound.PLAYER_HURT);
    stage.takePlayed();
    int flashesBefore = display.flashes().size();

    twoFingerSwipeUp(game);

    assertThat(stage.takePlayed()).contains(SoundCue.atListener(Sound.PLAYER_HEALED));
    assertThat(display.flashes().stream().skip(flashesBefore)).containsExactly(Flash.HEAL);
    RoundScreen healed = (RoundScreen) display.lastScreen();
    assertThat(healed.status().health()).isEqualTo(PlayerHealth.full());
    assertThat(healed.status().medikits()).contains(0);
  }

  @Test
  void without_a_medikit_the_wounded_are_told_so() {
    startArcade();
    playUntilHeard(Sound.PLAYER_HURT);

    twoFingerSwipeUp(game);

    assertThat(speaker.lastSpoken()).isEqualTo("Ich habe kein Medikit.");
    assertThat(display.lastScreen()).isEqualTo(roundScreen(WeaponKind.PISTOL, 15, false, 2));
  }

  @Test
  void emptying_wardrobe_and_kitchen_cupboard_in_level_one_gives_thirty_rounds_and_a_medikit() {
    startStory();
    walkTo(BEFORE_THE_WARDROBE);
    heading.turnTo(FRONT + 90);
    walkFrames(1);
    touch(game, swipeUp());
    walkTo(BEFORE_THE_KITCHEN_CUPBOARD);
    heading.turnTo(FRONT);
    walkFrames(1);
    touch(game, swipeUp());
    assertThat(speaker.lastSpoken())
        .isEqualTo(
            "Der Küchenschrank. Ganz hinten steht mein Verbandskasten."
                + " Mit einem Wisch mit zwei Fingern nach oben benutze ich es.");

    heading.turnTo(FRONT + 180);
    walkFrames(1);
    touch(game, swipeUp());

    assertThat(speaker.lastSpoken())
        .isEqualTo("Pistole, 15 von 15 Schuss, 30 im Vorrat. 3 von 3 Leben. 1 Medikit.");
  }

  @Test
  void the_map_marks_the_apartment_red_until_all_its_finds_are_picked_up() {
    startStory();
    twoFingerTap(game);

    assertThat(shownMap().picture().findAreas())
        .contains(new Tile(7, 8), new Tile(8, 8))
        .doesNotContain(new Tile(5, 7));
    touch(game, swipeUp());
    assertThat(speaker.lastSpoken()).endsWith("In einem Bereich liegt noch etwas.");

    continueFromThePause();
    walkTo(BEFORE_THE_WARDROBE);
    heading.turnTo(FRONT + 90);
    walkFrames(1);
    touch(game, swipeUp());
    walkTo(BEFORE_THE_KITCHEN_CUPBOARD);
    heading.turnTo(FRONT);
    walkFrames(1);
    touch(game, swipeUp());
    twoFingerTap(game);

    assertThat(shownMap().picture().findAreas()).isEmpty();
    touch(game, swipeUp());
    assertThat(speaker.lastSpoken()).endsWith("Hier liegt nichts mehr.");
  }

  @Test
  void the_surroundings_tell_that_something_still_lies_in_the_apartment() {
    startStory();
    walkTo(BEFORE_THE_KITCHEN_CUPBOARD);
    twoFingerTap(game);

    twoFingerTap(game);
    assertThat(speaker.lastSpoken()).endsWith("Hier liegt noch etwas.");

    continueFromThePause();
    walkTo(BEFORE_THE_WARDROBE);
    heading.turnTo(FRONT + 90);
    walkFrames(1);
    touch(game, swipeUp());
    walkTo(BEFORE_THE_KITCHEN_CUPBOARD);
    heading.turnTo(FRONT);
    walkFrames(1);
    touch(game, swipeUp());
    twoFingerTap(game);

    twoFingerTap(game);
    assertThat(speaker.lastSpoken()).doesNotContain("liegt noch etwas", "Fundbereich");
  }
}
