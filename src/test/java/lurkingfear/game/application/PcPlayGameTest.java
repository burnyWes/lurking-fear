package lurkingfear.game.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

import java.util.List;
import lurkingfear.game.domain.Angle;
import lurkingfear.game.domain.BriefingScreen;
import lurkingfear.game.domain.CalendarDate;
import lurkingfear.game.domain.DevicePlatform;
import lurkingfear.game.domain.FixedRandomness;
import lurkingfear.game.domain.Key;
import lurkingfear.game.domain.MapPicture;
import lurkingfear.game.domain.MapScreen;
import lurkingfear.game.domain.NoticeScreen;
import lurkingfear.game.domain.Position;
import lurkingfear.game.domain.RecordScreen;
import lurkingfear.game.domain.RoundScreen;
import lurkingfear.game.domain.SafeView;
import lurkingfear.game.domain.Sound;
import lurkingfear.game.domain.SoundCue;
import lurkingfear.game.domain.SplashScreen;
import lurkingfear.game.domain.TitleScreen;
import lurkingfear.game.domain.Turn;
import lurkingfear.game.domain.TurnSpeed;
import org.junit.jupiter.api.Test;

class PcPlayGameTest {

  private static final String HOW_TO_OPEN_MENU =
      "Screenreader jetzt ausschalten, bei NVDA mit NVDA plus Q. Drücke Enter, um das Hauptmenü"
          + " zu öffnen.";
  private static final String MENU_OPENED =
      "Hauptmenü. Wähle mit Pfeil links und rechts, bestätige mit Enter, I wiederholt."
          + " Storymodus";
  private static final String GESTURE_WORDS = "(?isU).*\\b(wisch|tipp|finger|handy).*";
  private static final long FRAME = 100;

  private final RecordingSpeaker speaker = new RecordingSpeaker();
  private final RecordingSoundStage stage = new RecordingSoundStage();
  private final RecordingDisplay display = new RecordingDisplay();
  private final RecordingMusicPlayer music = new RecordingMusicPlayer();
  private final InMemorySettingsStore settings = new InMemorySettingsStore();
  private final FakeHeadingSource sensor = new FakeHeadingSource();
  private final SteppingClock clock = new SteppingClock();
  private final PlayGame game =
      new PlayGame(
          speaker,
          stage,
          new RecordingHaptics(),
          display,
          music,
          settings,
          new InMemoryHighscoreStore(),
          new InMemoryRandomSetupStore(),
          sensor,
          clock,
          new FixedCalendar(new CalendarDate(28, 12, 2026)),
          new FixedRandomness(0),
          DevicePlatform.PC);

  @Test
  void asks_to_turn_off_the_screen_reader_and_to_press_enter() {
    game.begin();

    assertThat(speaker.lastSpoken()).isEqualTo(HOW_TO_OPEN_MENU);
  }

  @Test
  void i_repeats_the_start_announcement() {
    game.begin();

    press(Key.I);

    assertThat(speaker.spoken()).containsExactly(HOW_TO_OPEN_MENU, HOW_TO_OPEN_MENU);
  }

  @Test
  void enter_opens_the_main_menu_with_the_story_mode_selected() {
    openMenu();

    assertThat(speaker.lastSpoken()).isEqualTo(MENU_OPENED);
    assertThat(display.lastScreen()).isInstanceOf(TitleScreen.class);
  }

  @Test
  void space_opens_the_main_menu_too() {
    game.begin();

    press(Key.SPACE);

    assertThat(speaker.lastSpoken()).isEqualTo(MENU_OPENED);
  }

  @Test
  void escape_does_nothing_at_the_start() {
    game.begin();

    press(Key.ESCAPE);
    game.onFrame();

    assertThat(speaker.spoken()).containsExactly(HOW_TO_OPEN_MENU);
    assertThat(display.lastScreen()).isInstanceOf(SplashScreen.class);
  }

  @Test
  void the_sensor_is_never_asked_for_the_heading() {
    sensor.turnTo(77);
    openMenu();

    press(Key.ARROW_RIGHT);

    assertThat(speaker.lastSpoken()).isEqualTo("Zufallsmodus");
  }

  @Test
  void arrow_right_selects_the_next_item_with_sound_and_slide() {
    openMenu();
    stage.takePlayed();

    press(Key.ARROW_RIGHT);
    game.onFrame();

    assertThat(speaker.lastSpoken()).isEqualTo("Zufallsmodus");
    assertThat(stage.takePlayed()).containsExactly(SoundCue.atListener(Sound.MENU_SELECT));
    assertThat(display.lastSlide()).contains(Turn.RIGHT);
  }

  @Test
  void arrow_left_stops_at_the_first_item_and_names_it_again() {
    openMenu();

    press(Key.ARROW_LEFT);
    assertThat(speaker.lastSpoken()).isEqualTo("Tutorial");
    stage.takePlayed();

    press(Key.ARROW_LEFT);
    game.onFrame();

    assertThat(speaker.spoken()).endsWith("Tutorial", "Tutorial");
    assertThat(stage.takePlayed()).isEmpty();

    press(Key.ARROW_RIGHT);
    assertThat(speaker.lastSpoken()).isEqualTo("Storymodus");
  }

  @Test
  void a_repeated_arrow_does_not_step_further() {
    openMenu();

    game.onKeyPressed(Key.ARROW_RIGHT, false);
    game.onKeyPressed(Key.ARROW_RIGHT, true);
    game.onKeyPressed(Key.ARROW_RIGHT, true);
    game.onKeyReleased(Key.ARROW_RIGHT);

    assertThat(speaker.lastSpoken()).isEqualTo("Zufallsmodus");
  }

  @Test
  void i_describes_the_main_menu_with_keys() {
    openMenu();

    press(Key.I);

    assertThat(speaker.lastSpoken())
        .isEqualTo("Hauptmenü. Storymodus. Wähle mit Pfeil links und rechts, bestätige mit Enter.");
  }

  @Test
  void escape_in_the_main_menu_names_the_selected_item() {
    openMenu();
    press(Key.ARROW_RIGHT);

    press(Key.ESCAPE);

    assertThat(speaker.lastSpoken()).isEqualTo("Hauptmenü. Zufallsmodus");
  }

  @Test
  void enter_on_the_options_opens_them_and_arrow_up_turns_the_music_up() {
    openOptions();
    assertThat(speaker.lastSpoken()).startsWith("Optionen.");

    stepRight(4);
    assertThat(speaker.lastSpoken()).startsWith("Musiklautstärke an, 50 Prozent.");

    press(Key.ARROW_UP);

    assertThat(speaker.lastSpoken()).isEqualTo("Musiklautstärke an, 60 Prozent.");
    assertThat(settings.stored().orElseThrow().audio().music().level().percent()).isEqualTo(60);
  }

  @Test
  void holding_arrow_down_keeps_lowering() {
    openOptions();
    stepRight(4);

    game.onKeyPressed(Key.ARROW_DOWN, false);
    game.onKeyPressed(Key.ARROW_DOWN, true);
    game.onKeyPressed(Key.ARROW_DOWN, true);
    game.onKeyReleased(Key.ARROW_DOWN);

    assertThat(settings.stored().orElseThrow().audio().music().level().percent()).isEqualTo(20);
  }

  @Test
  void the_option_hints_name_keys() {
    openOptions();
    stepRight(4);

    assertThat(speaker.lastSpoken())
        .isEqualTo(
            "Musiklautstärke an, 50 Prozent. Enter schaltet ein und aus. Pfeil hoch für lauter,"
                + " Pfeil runter für leiser.");
  }

  @Test
  void escape_returns_from_the_options_to_the_options_item_of_the_main_menu() {
    openOptions();
    stepRight(4);

    press(Key.ESCAPE);

    assertThat(speaker.lastSpoken()).isEqualTo("Hauptmenü. Optionen");

    press(Key.ARROW_LEFT);
    assertThat(speaker.lastSpoken()).isEqualTo("Highscore");
  }

  @Test
  void escape_returns_from_the_highscore() {
    openMenu();
    stepRight(3);
    press(Key.ENTER);
    assertThat(speaker.lastSpoken()).endsWith("Escape kehrt zurück.");

    press(Key.ESCAPE);

    assertThat(speaker.lastSpoken()).isEqualTo("Hauptmenü. Highscore");
  }

  @Test
  void escape_returns_from_the_random_menu() {
    openMenu();
    stepRight(1);
    press(Key.ENTER);

    stepLeft(3);
    assertThat(speaker.lastSpoken()).startsWith("Levelgröße");
    press(Key.ARROW_UP);
    assertThat(speaker.lastSpoken()).isEqualTo("Levelgröße: Groß");

    press(Key.ESCAPE);

    assertThat(speaker.lastSpoken()).isEqualTo("Hauptmenü. Zufallsmodus");
  }

  @Test
  void escape_and_enter_in_the_briefing_start_the_round() {
    openTutorialBriefing();
    assertThat(speaker.lastSpoken()).endsWith("Drücke Enter, um zu starten.");

    press(Key.ESCAPE);

    assertThat(display.lastScreen()).isInstanceOf(RoundScreen.class);
  }

  @Test
  void enter_starts_the_story() {
    openMenu();
    press(Key.ENTER);
    press(Key.ENTER);

    press(Key.ENTER);

    assertThat(display.lastScreen()).isInstanceOf(RoundScreen.class);
  }

  @Test
  void holding_arrow_right_for_half_a_second_turns_ninety_per_second() {
    startTutorial();

    game.onKeyPressed(Key.ARROW_RIGHT, false);
    frames(5);

    assertThat(stage.heading().direction().degrees()).isCloseTo(45, within(1e-9));

    game.onKeyReleased(Key.ARROW_RIGHT);
    frames(5);

    assertThat(stage.heading().direction().degrees()).isCloseTo(45, within(1e-9));
  }

  @Test
  void shift_turns_three_times_as_fast() {
    startTutorial();

    game.onKeyPressed(Key.SHIFT, false);
    game.onKeyPressed(Key.ARROW_LEFT, false);
    frames(5);

    assertThat(stage.heading().direction().degrees()).isCloseTo(-135, within(1e-9));
  }

  @Test
  void space_shoots_once_per_press() {
    startTutorial();
    stage.takePlayed();

    game.onKeyPressed(Key.SPACE, false);
    assertThat(stage.takePlayed()).containsExactly(SoundCue.atListener(Sound.PISTOL_SHOT));

    game.onKeyPressed(Key.SPACE, true);
    assertThat(stage.takePlayed()).isEmpty();
  }

  @Test
  void r_reloads_and_c_switches_the_weapon() {
    startTutorial();
    press(Key.SPACE);
    stage.takePlayed();

    press(Key.R);
    assertThat(stage.takePlayed()).containsExactly(SoundCue.atListener(Sound.PISTOL_MAGAZINE_OUT));

    clock.advance(5000);
    game.onFrame();
    stage.takePlayed();
    press(Key.C);
    assertThat(stage.takePlayed()).containsExactly(SoundCue.atListener(Sound.SHOTGUN_SWITCH));
  }

  @Test
  void m_uses_a_medikit() {
    startTutorial();

    press(Key.M);

    assertThat(speaker.lastSpoken()).isEqualTo("Ich bin unverletzt.");
  }

  @Test
  void i_tells_the_status_and_the_keys_in_the_tutorial() {
    startTutorial();

    press(Key.I);

    assertThat(speaker.lastSpoken())
        .startsWith(
            "Leertaste schießt, R lädt nach, C wechselt die Waffe, I sagt den Status an, Escape"
                + " pausiert.");
  }

  @Test
  void holding_arrow_up_walks_and_releasing_it_stops() {
    startStory();
    Position start = stage.listener();

    game.onKeyPressed(Key.ARROW_UP, false);
    frames(10);
    Position walked = stage.listener();

    assertThat(walked.aheadMeters()).isLessThan(start.aheadMeters());

    game.onKeyReleased(Key.ARROW_UP);
    frames(5);

    assertThat(stage.listener()).isEqualTo(walked);
  }

  @Test
  void holding_arrow_down_walks_backward() {
    startStory();
    stepAhead(10);
    Position ahead = stage.listener();

    game.onKeyPressed(Key.ARROW_DOWN, false);
    frames(5);
    game.onKeyReleased(Key.ARROW_DOWN);

    assertThat(stage.listener().aheadMeters()).isGreaterThan(ahead.aheadMeters());
  }

  @Test
  void losing_the_focus_stops_walking_and_turning() {
    startStory();
    game.onKeyPressed(Key.ARROW_UP, false);
    game.onKeyPressed(Key.ARROW_RIGHT, false);
    frames(3);

    game.onKeysReleased();
    Position stopped = stage.listener();
    double facing = stage.heading().direction().degrees();
    frames(5);

    assertThat(stage.listener()).isEqualTo(stopped);
    assertThat(stage.heading().direction().degrees()).isEqualTo(facing);
  }

  @Test
  void escape_pauses_and_escape_in_the_pause_continues_facing_as_before() {
    startTutorial();
    game.onKeyPressed(Key.ARROW_RIGHT, false);
    frames(2);
    game.onKeyReleased(Key.ARROW_RIGHT);

    press(Key.ESCAPE);
    assertThat(speaker.lastSpoken()).startsWith("Pause.").contains("Escape spielt weiter.");
    press(Key.ARROW_RIGHT);
    assertThat(speaker.lastSpoken()).isEqualTo("Optionen");

    press(Key.ESCAPE);
    frames(1);

    assertThat(speaker.lastSpoken()).isEqualTo("Weiter.");
    assertThat(display.lastScreen()).isInstanceOf(RoundScreen.class);
    assertThat(stage.heading().direction().degrees()).isCloseTo(18, within(1e-9));
  }

  @Test
  void walking_resumes_after_the_pause_only_with_a_new_press() {
    startStory();
    game.onKeyPressed(Key.ARROW_UP, false);
    frames(3);
    press(Key.ESCAPE);
    press(Key.ESCAPE);
    Position resumed = stage.listener();

    frames(5);

    assertThat(stage.listener()).isEqualTo(resumed);
  }

  @Test
  void w_and_d_move_the_map_one_width_per_second_ahead_and_to_the_right() {
    startTutorial();
    press(Key.ESCAPE);
    Position center = shownMap().view().center();

    game.onKeyPressed(Key.W, false);
    game.onKeyPressed(Key.D, false);
    frames(2);

    Position moved = shownMap().view().center();
    assertThat(moved.aheadMeters()).isCloseTo(center.aheadMeters() + 1, within(1e-6));
    assertThat(moved.rightMeters()).isCloseTo(center.rightMeters() + 1, within(1e-6));
  }

  @Test
  void the_map_stops_moving_at_its_edge() {
    startTutorial();
    press(Key.ESCAPE);

    game.onKeyPressed(Key.D, false);
    frames(10);
    double atTheEdge = shownMap().view().center().rightMeters();
    frames(5);

    assertThat(shownMap().view().center().rightMeters()).isEqualTo(atTheEdge);
  }

  @Test
  void arrow_up_held_for_a_second_zooms_from_five_to_three_tiles() {
    startTutorial();
    press(Key.ESCAPE);
    stage.takePlayed();

    game.onKeyPressed(Key.ARROW_UP, false);
    frames(10);

    assertThat(shownMap().view().tilesAcross()).isEqualTo(3);
    assertThat(stage.takePlayed())
        .extracting(SoundCue::sound)
        .filteredOn(sound -> !Sound.MENU_EDGES.contains(sound))
        .containsExactly(Sound.MAP_ZOOM_IN, Sound.MAP_ZOOM_IN);
  }

  @Test
  void u_describes_the_surroundings_in_the_pause() {
    startTutorial();
    press(Key.ESCAPE);
    int spokenBefore = speaker.spoken().size();

    press(Key.U);

    assertThat(speaker.spoken()).hasSize(spokenBefore + 1);
    assertThat(speaker.lastSpoken()).isNotEqualTo(speaker.spoken().get(spokenBefore - 1));
  }

  @Test
  void the_turn_speed_can_be_raised_reset_and_is_used_in_the_round() {
    openOptions();
    stepRight(7);
    assertThat(speaker.lastSpoken())
        .isEqualTo(
            "Drehtempo 90 Grad pro Sekunde, schnell 270. Pfeil hoch für schneller, Pfeil runter"
                + " für langsamer, Enter setzt auf 90 zurück.");

    press(Key.ARROW_UP);
    assertThat(speaker.lastSpoken()).isEqualTo("Drehtempo 105 Grad pro Sekunde, schnell 315.");

    press(Key.ENTER);
    assertThat(speaker.lastSpoken()).isEqualTo("Drehtempo 90 Grad pro Sekunde, schnell 270.");

    for (int step = 0; step < 7; step++) {
      press(Key.ARROW_UP);
    }
    assertThat(speaker.lastSpoken()).isEqualTo("Schneller geht es nicht.");
    assertThat(settings.stored().orElseThrow().turnSpeed()).isEqualTo(new TurnSpeed(180));

    press(Key.ESCAPE);
    stepLeft(5);
    press(Key.ENTER);
    press(Key.ENTER);
    game.onKeyPressed(Key.ARROW_RIGHT, false);
    frames(5);

    assertThat(stage.heading().direction().degrees()).isCloseTo(90, within(1e-9));
  }

  @Test
  void a_whole_tutorial_by_keys_ends_on_a_result_that_escape_leaves() {
    finishTutorial();
    assertThat(speaker.lastSpoken())
        .endsWith(
            "Wähle mit Pfeil links und rechts, bestätige mit Enter, I wiederholt. Erneut"
                + " versuchen.");

    press(Key.ESCAPE);

    assertThat(speaker.lastSpoken()).isEqualTo(MENU_OPENED);
  }

  @Test
  void the_result_is_chosen_with_arrows_and_enter() {
    finishTutorial();

    press(Key.ARROW_RIGHT);
    assertThat(speaker.lastSpoken()).isEqualTo("Hauptmenü");
    assertThat(display.lastScreen()).isInstanceOf(RecordScreen.class);
    press(Key.ARROW_RIGHT);
    assertThat(speaker.lastSpoken()).isEqualTo("Hauptmenü");
    press(Key.ARROW_LEFT);
    assertThat(speaker.lastSpoken()).isEqualTo("Erneut versuchen");

    press(Key.ENTER);

    assertThat(display.lastScreen()).isInstanceOf(RoundScreen.class);
  }

  @Test
  void escape_in_the_result_opens_the_main_menu() {
    finishTutorial();
    stage.takePlayed();

    press(Key.ESCAPE);

    assertThat(stage.takePlayed()).containsExactly(SoundCue.atListener(Sound.MENU_CLOSE));
    assertThat(speaker.lastSpoken()).isEqualTo(MENU_OPENED);
    assertThat(display.lastScreen()).isInstanceOf(TitleScreen.class);
  }

  @Test
  void arrows_choose_in_the_story_menu_and_escape_returns_to_the_main_menu() {
    openMenu();
    press(Key.ENTER);
    assertThat(speaker.lastSpoken())
        .isEqualTo(
            "Storymodus. Wähle mit Pfeil links und rechts, bestätige mit Enter. Neues Spiel");

    press(Key.ARROW_RIGHT);
    assertThat(speaker.lastSpoken()).isEqualTo("Spiel laden");
    press(Key.ARROW_LEFT);
    press(Key.ARROW_LEFT);
    assertThat(speaker.lastSpoken()).isEqualTo("Zurück");

    press(Key.ESCAPE);

    assertThat(speaker.lastSpoken()).isEqualTo("Hauptmenü. Storymodus");
    assertThat(display.lastScreen()).isInstanceOf(TitleScreen.class);
  }

  @Test
  void arrows_enter_the_password_and_load_level_two_with_a_fresh_loadout() {
    openPasswordEntry();
    assertThat(speaker.lastSpoken())
        .isEqualTo("Passwort eingeben. Drücke vier Pfeiltasten. Escape bricht ab.");

    press(Key.ARROW_LEFT);
    assertThat(speaker.lastSpoken()).isEqualTo("links");
    press(Key.I);
    assertThat(speaker.lastSpoken())
        .isEqualTo(
            "Passwort eingeben. Eingegeben: links. Drücke vier Pfeiltasten. Escape bricht ab.");
    game.onKeyPressed(Key.ARROW_UP, false);
    game.onKeyPressed(Key.ARROW_UP, true);
    game.onKeyReleased(Key.ARROW_UP);
    press(Key.ARROW_RIGHT);
    assertThat(display.lastScreen()).isEqualTo(new NoticeScreen("Passwort eingeben", "← ↑ → _"));
    press(Key.ARROW_RIGHT);

    assertThat(display.lastScreen()).isInstanceOf(BriefingScreen.class);
    assertThat(speaker.lastSpoken())
        .contains("Passwort: links, oben, rechts, rechts.")
        .doesNotContain("mitgenommen");
    press(Key.ENTER);
    assertThat(display.lastScreen()).isInstanceOf(RoundScreen.class);
  }

  @Test
  void escape_in_the_password_entry_returns_to_the_story_menu() {
    openPasswordEntry();
    press(Key.ARROW_DOWN);

    press(Key.ESCAPE);

    assertThat(speaker.lastSpoken()).isEqualTo("Storymodus. Spiel laden");
    press(Key.ENTER);
    assertThat(display.lastScreen()).isEqualTo(new NoticeScreen("Passwort eingeben", "_ _ _ _"));
  }

  @Test
  void arrows_turn_the_dial_and_crack_the_safe_in_the_test_level() {
    openPasswordEntry();
    press(Key.ARROW_DOWN);
    press(Key.ARROW_DOWN);
    press(Key.ARROW_UP);
    press(Key.ARROW_UP);
    press(Key.ENTER);
    stepAhead(25);
    assertThat(speaker.lastSpoken())
        .isEqualTo(
            "Ein Tresor. Dreh mit Pfeil links und rechts am Rad. Wechsle die Richtung, um eine"
                + " Zahl festzulegen. Bleib auf der dritten Zahl stehen, um ihn zu öffnen. Drücke"
                + " Pfeil runter, um zu gehen.");

    turnDial(Key.ARROW_RIGHT, 3);
    turnDial(Key.ARROW_LEFT, 37);
    turnDial(Key.ARROW_RIGHT, 3);
    frames(9);
    assertThat(display.lastScreen()).isEqualTo(new SafeView("Tresor", new Angle(81), 2));
    frames(1);

    assertThat(speaker.lastSpoken()).isEqualTo("Der Tresor ist offen. Darin liegt ein Schlüssel.");
    frames(1);
    assertThat(display.lastScreen()).isInstanceOf(RoundScreen.class);
  }

  @Test
  void arrow_down_leaves_the_safe_and_escape_pauses_at_it() {
    openPasswordEntry();
    press(Key.ARROW_DOWN);
    press(Key.ARROW_DOWN);
    press(Key.ARROW_UP);
    press(Key.ARROW_UP);
    press(Key.ENTER);
    stepAhead(25);

    press(Key.ESCAPE);
    press(Key.ESCAPE);
    assertThat(speaker.lastSpoken()).isEqualTo("Tresor.");

    press(Key.ARROW_DOWN);
    assertThat(display.lastScreen()).isInstanceOf(RoundScreen.class);
  }

  private void turnDial(Key arrow, int numbers) {
    for (int number = 0; number < numbers; number++) {
      press(arrow);
    }
  }

  private void openPasswordEntry() {
    openMenu();
    press(Key.ENTER);
    press(Key.ARROW_RIGHT);
    press(Key.ENTER);
  }

  private void finishTutorial() {
    startTutorial();
    killFiveZombies();
    while (!(display.lastScreen() instanceof RecordScreen)) {
      frames(1);
    }
  }

  @Test
  void nothing_spoken_on_the_pc_mentions_a_gesture() {
    startTutorial();
    press(Key.I);
    press(Key.ESCAPE);
    press(Key.I);
    stepRight(1);
    press(Key.ENTER);
    for (int step = 0; step < 9; step++) {
      press(Key.ARROW_RIGHT);
    }
    for (int step = 0; step < 9; step++) {
      press(Key.ARROW_LEFT);
    }
    press(Key.I);
    press(Key.ESCAPE);
    stepRight(1);
    press(Key.ENTER);
    stepRight(3);
    press(Key.ENTER);
    press(Key.I);
    press(Key.ESCAPE);
    stepLeft(2);
    press(Key.ENTER);
    press(Key.I);
    stepLeft(3);
    press(Key.I);
    press(Key.ENTER);

    List<String> spoken = speaker.spoken();
    assertThat(spoken).hasSizeGreaterThan(30);
    assertThat(spoken).noneMatch(text -> text.matches(GESTURE_WORDS));
  }

  private void killFiveZombies() {
    long[] flightTimes = {100, 250, 500, 750, 950};
    for (int kill = 0; kill < 5; kill++) {
      if (kill > 0) {
        clock.advance(5000);
        game.onFrame();
      }
      press(Key.SPACE);
      clock.advance(flightTimes[kill]);
      game.onFrame();
    }
  }

  private MapPicture shownMap() {
    List<MapPicture> redrawn = display.redrawn();
    return redrawn.isEmpty() ? ((MapScreen) display.lastScreen()).picture() : redrawn.getLast();
  }

  private void stepAhead(int framesWalked) {
    game.onKeyPressed(Key.ARROW_UP, false);
    frames(framesWalked);
    game.onKeyReleased(Key.ARROW_UP);
  }

  private void openMenu() {
    game.begin();
    press(Key.ENTER);
  }

  private void openOptions() {
    openMenu();
    stepRight(4);
    press(Key.ENTER);
  }

  private void openTutorialBriefing() {
    openMenu();
    stepLeft(1);
    press(Key.ENTER);
  }

  private void startTutorial() {
    openTutorialBriefing();
    press(Key.ENTER);
  }

  private void startStory() {
    openMenu();
    press(Key.ENTER);
    press(Key.ENTER);
    press(Key.ENTER);
  }

  private void stepRight(int steps) {
    for (int step = 0; step < steps; step++) {
      press(Key.ARROW_RIGHT);
    }
  }

  private void stepLeft(int steps) {
    for (int step = 0; step < steps; step++) {
      press(Key.ARROW_LEFT);
    }
  }

  private void press(Key key) {
    game.onKeyPressed(key, false);
    game.onKeyReleased(key);
  }

  private void frames(int count) {
    for (int frame = 0; frame < count; frame++) {
      clock.advance(FRAME);
      game.onFrame();
    }
  }

  @Test
  void h_in_the_pause_repeats_the_last_hint() {
    startTutorial();
    press(Key.ESCAPE);

    press(Key.H);

    assertThat(speaker.lastSpoken()).isEqualTo("Noch kein Hinweis.");
  }

  @Test
  void i_in_the_pause_of_the_tutorial_leaves_out_the_hint_key() {
    startTutorial();
    press(Key.ESCAPE);

    press(Key.I);

    assertThat(speaker.lastSpoken()).doesNotContain("H wiederholt");
  }
}
