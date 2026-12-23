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

class PlayTutorialTest {

  private static final ScreenSize SCREEN = new ScreenSize(400, 800);
  private static final Position ZOMBIE_SPOT = new Position(1.5, 2.5);
  private static final double FRONT = 40;
  private static final long FLIGHT_TIME = 100;

  private final RecordingSpeaker speaker = new RecordingSpeaker();
  private final RecordingSoundStage stage = new RecordingSoundStage();
  private final FakeHeadingSource heading = new FakeHeadingSource();
  private final SteppingClock clock = new SteppingClock();
  private final PlayTutorial tutorial =
      new PlayTutorial(speaker, stage, heading, clock, new FixedRandomness(0));

  @Test
  void explains_how_to_start() {
    tutorial.begin();

    assertThat(speaker.lastSpoken()).contains("tippe");
  }

  @Test
  void stays_silent_until_the_first_tap() {
    tutorial.begin();
    tutorial.onFrame();
    tutorial.onTouch(swipeDown(), SCREEN);

    assertThat(stage.takePlayed()).isEmpty();
  }

  @Test
  void a_tap_places_the_player_and_lets_the_zombie_be_heard() {
    startRound();

    assertThat(stage.listener()).isEqualTo(new Position(1.5, 0.5));
    assertThat(stage.takePlayed())
        .containsExactly(
            SoundCue.at(Sound.ZOMBIE_MOAN_1, ZOMBIE_SPOT),
            SoundCue.at(Sound.ZOMBIE_SHUFFLE_1, ZOMBIE_SPOT));
    assertThat(speaker.lastSpoken()).contains("Zombie");
  }

  @Test
  void a_swipe_down_is_heard_only_as_the_shot() {
    startRound();
    stage.takePlayed();

    tutorial.onTouch(swipeDown(), SCREEN);

    assertThat(stage.takePlayed()).containsExactly(SoundCue.atListener(Sound.PISTOL_SHOT));
  }

  @Test
  void the_tap_fixes_straight_ahead() {
    startRound();
    tutorial.onTouch(swipeDown(), SCREEN);
    stage.takePlayed();

    clock.advance(FLIGHT_TIME);
    tutorial.onFrame();

    assertThat(stage.takePlayed()).extracting(SoundCue::sound).contains(Sound.HEADSHOT);
  }

  @Test
  void turning_away_makes_the_shot_miss_and_hit_the_wall() {
    startRound();
    stage.takePlayed();
    heading.turnTo(FRONT + 30);
    tutorial.onTouch(swipeDown(), SCREEN);
    stage.takePlayed();

    clock.advance(FLIGHT_TIME);
    tutorial.onFrame();
    assertThat(stage.takePlayed()).isEmpty();

    clock.advance(45);
    tutorial.onFrame();
    assertThat(stage.takePlayed()).extracting(SoundCue::sound).containsExactly(Sound.WALL_IMPACT);
  }

  @Test
  void each_frame_turns_the_listener_with_the_player() {
    startRound();
    heading.turnTo(FRONT + 30);

    tutorial.onFrame();

    assertThat(stage.heading().direction().degrees()).isEqualTo(30);
  }

  @Test
  void frames_keep_the_zombie_audible() {
    startRound();
    stage.takePlayed();
    clock.advance(800);

    tutorial.onFrame();

    assertThat(stage.takePlayed())
        .containsExactly(SoundCue.at(Sound.ZOMBIE_SHUFFLE_2, ZOMBIE_SPOT));
  }

  @Test
  void swipe_right_reloads() {
    startRound();
    tutorial.onTouch(swipeDown(), SCREEN);
    stage.takePlayed();

    tutorial.onTouch(swipeRight(), SCREEN);

    assertThat(stage.takePlayed()).containsExactly(SoundCue.atListener(Sound.PISTOL_RELOAD));
  }

  @Test
  void other_gestures_stay_silent_during_the_round() {
    startRound();
    stage.takePlayed();
    int spokenBefore = speaker.spoken().size();

    tutorial.onTouch(swipeLeft(), SCREEN);
    tutorial.onTouch(tap(), SCREEN);
    tutorial.onTouch(diagonal(), SCREEN);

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
    tutorial.onFrame();
    int spokenBefore = speaker.spoken().size();

    tutorial.onTouch(swipeDown(), SCREEN);
    assertThat(speaker.spoken()).hasSize(spokenBefore);

    clock.advance(FLIGHT_TIME);
    tutorial.onFrame();
    tutorial.onFrame();
    assertThat(speaker.spoken()).hasSize(spokenBefore + 1);
    assertThat(speaker.lastSpoken()).startsWith("Tutorial geschafft.");
  }

  @Test
  void a_tap_after_the_round_starts_the_next_one() {
    startRound();
    killFiveZombies();
    stage.takePlayed();

    tutorial.onTouch(tap(), SCREEN);

    assertThat(stage.takePlayed()).contains(SoundCue.at(Sound.ZOMBIE_SHUFFLE_1, ZOMBIE_SPOT));
  }

  @Test
  void the_finished_round_stays_silent() {
    startRound();
    killFiveZombies();
    stage.takePlayed();
    clock.advance(10_000);

    tutorial.onFrame();
    tutorial.onTouch(swipeDown(), SCREEN);

    assertThat(stage.takePlayed()).isEmpty();
  }

  private void startRound() {
    tutorial.begin();
    heading.turnTo(FRONT);
    tutorial.onTouch(tap(), SCREEN);
  }

  private void killFiveZombies() {
    killFourZombies();
    clock.advance(5000);
    tutorial.onFrame();
    shootAndLetTheBulletLand();
  }

  private void killFourZombies() {
    shootAndLetTheBulletLand();
    for (int kill = 1; kill < 4; kill++) {
      clock.advance(5000);
      tutorial.onFrame();
      shootAndLetTheBulletLand();
    }
  }

  private void shootAndLetTheBulletLand() {
    tutorial.onTouch(swipeDown(), SCREEN);
    clock.advance(FLIGHT_TIME);
    tutorial.onFrame();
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
