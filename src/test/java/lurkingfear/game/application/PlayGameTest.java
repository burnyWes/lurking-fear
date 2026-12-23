package lurkingfear.game.application;

import static org.assertj.core.api.Assertions.assertThat;

import lurkingfear.game.domain.FixedRandomness;
import lurkingfear.game.domain.Position;
import lurkingfear.game.domain.ScreenSize;
import lurkingfear.game.domain.Sound;
import lurkingfear.game.domain.SoundCue;
import lurkingfear.game.domain.TouchSample;
import lurkingfear.game.domain.TouchTrace;
import org.junit.jupiter.api.Test;

class PlayGameTest {

  private static final ScreenSize SCREEN = new ScreenSize(400, 800);
  private static final Position ZOMBIE_SPOT = new Position(1.5, 2.5);
  private static final double FRONT = 40;
  private static final long FLIGHT_TIME = 100;
  private static final Position ARCADE_SPAWN = new Position(10, 19.5);
  private static final long ARCADE_FLIGHT_TIME = 475;
  private static final String MENU_OPENED =
      "Hauptmenü. Dreh dich, um zu wählen, tippe zum Bestätigen. Tutorial";

  private final RecordingSpeaker speaker = new RecordingSpeaker();
  private final RecordingSoundStage stage = new RecordingSoundStage();
  private final FakeHeadingSource heading = new FakeHeadingSource();
  private final SteppingClock clock = new SteppingClock();
  private final PlayGame game =
      new PlayGame(speaker, stage, heading, clock, new FixedRandomness(0));

  @Test
  void explains_how_to_open_the_main_menu() {
    game.begin();

    assertThat(speaker.lastSpoken())
        .isEqualTo(
            "VoiceOver jetzt mit Dreifachklick ausschalten. Halte das iPhone vor dich und tippe,"
                + " um das Hauptmenü zu öffnen.");
  }

  @Test
  void stays_silent_until_the_first_tap() {
    game.begin();
    game.onFrame();
    game.onTouch(swipeDown(), SCREEN);

    assertThat(stage.takePlayed()).isEmpty();
  }

  @Test
  void the_first_tap_opens_the_main_menu_with_the_tutorial_selected() {
    openMenu();

    assertThat(speaker.lastSpoken()).isEqualTo(MENU_OPENED);
    assertThat(stage.listener()).isNull();
    assertThat(stage.takePlayed()).isEmpty();
  }

  @Test
  void turning_right_selects_arcade_and_turning_back_the_tutorial() {
    openMenu();

    heading.turnTo(FRONT + 30);
    game.onFrame();
    assertThat(speaker.lastSpoken()).isEqualTo("Arcade-Modus");

    heading.turnTo(FRONT);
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

    heading.turnTo(FRONT - 40);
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
    openMenu();

    game.onTouch(tap(), SCREEN);

    assertThat(stage.takePlayed())
        .containsExactly(
            SoundCue.atListener(Sound.MENU_CONFIRM),
            SoundCue.at(Sound.ZOMBIE_MOAN_1, ZOMBIE_SPOT),
            SoundCue.at(Sound.ZOMBIE_SHUFFLE_1, ZOMBIE_SPOT));
  }

  @Test
  void a_tap_on_arcade_starts_the_arcade_round_straight_ahead() {
    openMenu();
    heading.turnTo(FRONT + 30);
    game.onFrame();
    stage.takePlayed();
    int spokenBefore = speaker.spoken().size();

    game.onTouch(tap(), SCREEN);

    assertThat(speaker.spoken()).hasSize(spokenBefore + 1);
    assertThat(speaker.lastSpoken()).isEqualTo("Arcade-Modus");
    assertThat(stage.listener()).isEqualTo(new Position(10, 10));
    assertThat(stage.takePlayed())
        .containsExactly(
            SoundCue.atListener(Sound.MENU_CONFIRM),
            SoundCue.at(Sound.ZOMBIE_MOAN_1, ARCADE_SPAWN),
            SoundCue.at(Sound.ZOMBIE_SHUFFLE_1, ARCADE_SPAWN));
  }

  @Test
  void the_arcade_round_fixes_straight_ahead_anew() {
    openMenu();
    heading.turnTo(FRONT + 30);
    game.onFrame();
    game.onTouch(tap(), SCREEN);
    game.onTouch(swipeDown(), SCREEN);
    stage.takePlayed();

    clock.advance(ARCADE_FLIGHT_TIME - 1);
    game.onFrame();
    assertThat(stage.takePlayed()).extracting(SoundCue::sound).doesNotContain(Sound.HEADSHOT);

    clock.advance(1);
    game.onFrame();
    assertThat(stage.takePlayed()).extracting(SoundCue::sound).contains(Sound.HEADSHOT);
  }

  @Test
  void a_tap_on_the_tutorial_explains_the_round() {
    startRound();

    assertThat(speaker.lastSpoken())
        .isEqualTo(
            "Vor dir steht ein Zombie. Nach unten wischen schießt, nach rechts wischen lädt"
                + " nach, nach links wischen wechselt die Waffe.");
  }

  @Test
  void a_tap_without_selection_asks_to_turn_back() {
    openMenu();
    heading.turnTo(FRONT - 40);
    game.onFrame();
    stage.takePlayed();

    game.onTouch(tap(), SCREEN);

    assertThat(speaker.lastSpoken())
        .isEqualTo("Kein Menüpunkt ausgewählt. Dreh dich zurück nach vorne.");
    assertThat(stage.takePlayed()).isEmpty();
    assertThat(stage.listener()).isNull();
  }

  @Test
  void swipes_in_the_menu_stay_silent() {
    openMenu();
    int spokenBefore = speaker.spoken().size();

    game.onTouch(swipeDown(), SCREEN);
    game.onTouch(swipeRight(), SCREEN);
    game.onTouch(swipeLeft(), SCREEN);

    assertThat(speaker.spoken()).hasSize(spokenBefore);
    assertThat(stage.takePlayed()).isEmpty();
  }

  @Test
  void starting_the_round_places_the_player_and_lets_the_zombie_be_heard() {
    startRound();

    assertThat(stage.listener()).isEqualTo(new Position(1.5, 0.5));
    assertThat(stage.takePlayed())
        .containsExactly(
            SoundCue.atListener(Sound.MENU_CONFIRM),
            SoundCue.at(Sound.ZOMBIE_MOAN_1, ZOMBIE_SPOT),
            SoundCue.at(Sound.ZOMBIE_SHUFFLE_1, ZOMBIE_SPOT));
    assertThat(speaker.lastSpoken()).contains("Zombie");
  }

  @Test
  void a_swipe_down_is_heard_only_as_the_shot() {
    startRound();
    stage.takePlayed();

    game.onTouch(swipeDown(), SCREEN);

    assertThat(stage.takePlayed()).containsExactly(SoundCue.atListener(Sound.PISTOL_SHOT));
  }

  @Test
  void starting_the_round_fixes_straight_ahead() {
    startRound();
    game.onTouch(swipeDown(), SCREEN);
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
    game.onTouch(swipeDown(), SCREEN);
    stage.takePlayed();

    clock.advance(FLIGHT_TIME);
    game.onFrame();
    assertThat(stage.takePlayed()).isEmpty();

    clock.advance(45);
    game.onFrame();
    assertThat(stage.takePlayed()).extracting(SoundCue::sound).containsExactly(Sound.WALL_IMPACT);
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
    game.onTouch(swipeDown(), SCREEN);
    stage.takePlayed();

    game.onTouch(swipeRight(), SCREEN);

    assertThat(stage.takePlayed()).containsExactly(SoundCue.atListener(Sound.PISTOL_RELOAD));
  }

  @Test
  void other_gestures_stay_silent_during_the_round() {
    startRound();
    stage.takePlayed();
    int spokenBefore = speaker.spoken().size();

    game.onTouch(tap(), SCREEN);
    game.onTouch(diagonal(), SCREEN);

    assertThat(stage.takePlayed()).isEmpty();
    assertThat(speaker.spoken()).hasSize(spokenBefore);
  }

  @Test
  void swipe_left_switches_weapons_with_sound_and_announcement() {
    startRound();
    stage.takePlayed();

    game.onTouch(swipeLeft(), SCREEN);
    assertThat(stage.takePlayed()).containsExactly(SoundCue.atListener(Sound.WEAPON_SWITCH));
    assertThat(speaker.lastSpoken()).isEqualTo("Schrotflinte");

    game.onTouch(swipeLeft(), SCREEN);
    assertThat(stage.takePlayed()).containsExactly(SoundCue.atListener(Sound.WEAPON_SWITCH));
    assertThat(speaker.lastSpoken()).isEqualTo("Pistole");
  }

  @Test
  void the_shotgun_is_heard_half_a_second_after_the_switch() {
    startRound();
    game.onTouch(swipeLeft(), SCREEN);
    stage.takePlayed();

    clock.advance(500);
    game.onTouch(swipeDown(), SCREEN);

    assertThat(stage.takePlayed()).containsExactly(SoundCue.atListener(Sound.SHOTGUN_SHOT));
  }

  @Test
  void swipe_left_after_the_round_does_nothing() {
    startRound();
    killFiveZombies();
    stage.takePlayed();
    int spokenBefore = speaker.spoken().size();

    game.onTouch(swipeLeft(), SCREEN);

    assertThat(stage.takePlayed()).isEmpty();
    assertThat(speaker.spoken()).hasSize(spokenBefore);
  }

  @Test
  void announces_the_statistics_after_five_kills() {
    startRound();
    killFiveZombies();

    assertThat(speaker.lastSpoken()).startsWith("Tutorial geschafft. 5 Zombies in 21 Sekunden.");
  }

  @Test
  void announces_the_statistics_with_the_lethal_impact_not_with_the_shot() {
    startRound();
    killFourZombies();
    clock.advance(5000);
    game.onFrame();
    int spokenBefore = speaker.spoken().size();

    game.onTouch(swipeDown(), SCREEN);
    assertThat(speaker.spoken()).hasSize(spokenBefore);

    clock.advance(FLIGHT_TIME);
    game.onFrame();
    game.onFrame();
    assertThat(speaker.spoken()).hasSize(spokenBefore + 1);
    assertThat(speaker.lastSpoken()).startsWith("Tutorial geschafft.");
  }

  @Test
  void a_tap_after_the_round_opens_the_main_menu_facing_anew() {
    startRound();
    killFiveZombies();
    stage.takePlayed();
    heading.turnTo(FRONT + 90);

    game.onTouch(tap(), SCREEN);
    assertThat(speaker.lastSpoken()).isEqualTo(MENU_OPENED);
    assertThat(stage.takePlayed()).isEmpty();

    heading.turnTo(FRONT + 120);
    game.onFrame();
    assertThat(speaker.lastSpoken()).isEqualTo("Arcade-Modus");
  }

  @Test
  void the_finished_round_stays_silent() {
    startRound();
    killFiveZombies();
    stage.takePlayed();
    clock.advance(10_000);

    game.onFrame();
    game.onTouch(swipeDown(), SCREEN);

    assertThat(stage.takePlayed()).isEmpty();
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
            "Du bist tot. 0 Zombies in 34 Sekunden. 0 Schüsse, 0 Treffer, davon 0 Kopfschüsse."
                + " Tippe, um das Hauptmenü zu öffnen.");
  }

  @Test
  void gestures_during_the_death_scream_do_nothing() {
    startArcade();
    biteToDeath();
    stage.takePlayed();
    int spokenBefore = speaker.spoken().size();

    clock.advance(1000);
    game.onTouch(swipeDown(), SCREEN);
    game.onTouch(swipeRight(), SCREEN);
    game.onTouch(tap(), SCREEN);
    game.onFrame();

    assertThat(stage.takePlayed()).isEmpty();
    assertThat(speaker.spoken()).hasSize(spokenBefore);
  }

  @Test
  void the_listener_keeps_turning_during_the_death_scream() {
    startArcade();
    biteToDeath();

    heading.turnTo(FRONT + 60);
    game.onFrame();

    assertThat(stage.heading().direction().degrees()).isEqualTo(30);
  }

  @Test
  void a_tap_after_the_death_statistics_opens_the_main_menu() {
    startArcade();
    biteToDeath();
    clock.advance(3000);
    game.onFrame();

    game.onTouch(tap(), SCREEN);

    assertThat(speaker.lastSpoken()).isEqualTo(MENU_OPENED);
  }

  private void startArcade() {
    openMenu();
    heading.turnTo(FRONT + 30);
    game.onFrame();
    game.onTouch(tap(), SCREEN);
  }

  private void biteToDeath() {
    for (long untilNextBite : new long[] {18_000, 8_000, 8_000}) {
      stage.takePlayed();
      clock.advance(untilNextBite);
      game.onFrame();
    }
  }

  private void openMenu() {
    game.begin();
    heading.turnTo(FRONT);
    game.onTouch(tap(), SCREEN);
  }

  private void startRound() {
    openMenu();
    game.onTouch(tap(), SCREEN);
  }

  private void killFiveZombies() {
    killFourZombies();
    clock.advance(5000);
    game.onFrame();
    shootAndLetTheBulletLand();
  }

  private void killFourZombies() {
    shootAndLetTheBulletLand();
    for (int kill = 1; kill < 4; kill++) {
      clock.advance(5000);
      game.onFrame();
      shootAndLetTheBulletLand();
    }
  }

  private void shootAndLetTheBulletLand() {
    game.onTouch(swipeDown(), SCREEN);
    clock.advance(FLIGHT_TIME);
    game.onFrame();
  }

  private static TouchTrace tap() {
    return move(0, 0);
  }

  private static TouchTrace swipeDown() {
    return move(0, 150);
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
}
