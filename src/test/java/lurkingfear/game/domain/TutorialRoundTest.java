package lurkingfear.game.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.within;

import java.util.List;
import org.junit.jupiter.api.Test;

class TutorialRoundTest {

  private static final Moment START = new Moment(0);
  private static final Position ZOMBIE_SPOT = new Position(1.5, 2.5);
  private static final Angle STRAIGHT_AHEAD = new Angle(0);
  private static final Angle BODY_ONLY = new Angle(5);
  private static final Angle FAR_OFF = new Angle(30);
  private static final Angle BACKWARDS = new Angle(180);
  private static final Position FRONT_WALL_CENTER = new Position(1.5, 3.0);
  private static final Position FRONT_WALL_RIGHT_OF_ZOMBIE = new Position(2.943, 3.0);
  private static final Position BACK_WALL_BEHIND_PLAYER = new Position(1.5, 0.0);
  private static final Milliseconds RESPAWN_DELAY = new Milliseconds(5000);
  private static final Milliseconds FLIGHT_TIME = new Milliseconds(100);

  private final TutorialRound round = TutorialRound.begin(START, new FixedRandomness(0));
  private Moment latest = new Moment(1500);

  @Test
  void player_stands_on_the_bottom_middle_tile() {
    assertThat(round.playerPosition()).isEqualTo(new Position(1.5, 0.5));
  }

  @Test
  void zombie_makes_itself_heard_from_the_top_middle_tile() {
    assertThat(round.advance(START))
        .containsExactly(
            SoundCue.at(Sound.ZOMBIE_MOAN_1, ZOMBIE_SPOT),
            SoundCue.at(Sound.ZOMBIE_SHUFFLE_1, ZOMBIE_SPOT));
  }

  @Test
  void pulling_the_trigger_is_heard_only_as_the_shot() {
    assertThat(round.shoot(STRAIGHT_AHEAD, START))
        .containsExactly(SoundCue.atListener(Sound.PISTOL_SHOT));
  }

  @Test
  void a_well_aimed_shot_is_a_lethal_headshot() {
    round.advance(START);
    round.shoot(STRAIGHT_AHEAD, START);

    assertThat(round.advance(START.plus(FLIGHT_TIME)))
        .containsExactly(impact(Sound.HEADSHOT), impact(Sound.ZOMBIE_DEATH));
  }

  @Test
  void the_impact_is_heard_once_the_bullet_has_flown_two_meters() {
    round.advance(START);
    round.shoot(STRAIGHT_AHEAD, START);

    assertThat(round.advance(START.plus(new Milliseconds(99)))).isEmpty();
    assertThat(round.advance(START.plus(FLIGHT_TIME))).contains(impact(Sound.HEADSHOT));
  }

  @Test
  void the_third_body_impact_kills() {
    round.advance(START);
    round.shoot(BODY_ONLY, new Moment(0));
    round.shoot(BODY_ONLY, new Moment(50));
    assertThat(round.advance(new Moment(100))).containsExactly(impact(Sound.BODY_IMPACT));

    round.shoot(BODY_ONLY, new Moment(100));
    assertThat(round.advance(new Moment(150))).containsExactly(impact(Sound.BODY_IMPACT));
    assertThat(round.advance(new Moment(200)))
        .containsExactly(impact(Sound.BODY_IMPACT), impact(Sound.ZOMBIE_DEATH));
  }

  @Test
  void a_miss_flies_on_and_hits_the_wall_behind_the_zombie() {
    round.advance(START);

    assertThat(round.shoot(FAR_OFF, START)).containsExactly(SoundCue.atListener(Sound.PISTOL_SHOT));
    assertThat(round.advance(START.plus(FLIGHT_TIME))).isEmpty();
    assertWallImpactAt(round.advance(new Moment(145)), FRONT_WALL_RIGHT_OF_ZOMBIE);
  }

  @Test
  void a_shot_backwards_hits_the_wall_right_behind_the_player() {
    round.advance(START);
    round.shoot(BACKWARDS, START);

    assertThat(round.advance(new Moment(24))).isEmpty();
    assertWallImpactAt(round.advance(new Moment(25)), BACK_WALL_BEHIND_PLAYER);
  }

  @Test
  void a_miss_is_judged_only_once() {
    round.advance(START);
    round.shoot(FAR_OFF, START);

    assertThat(round.advance(new Moment(100))).isEmpty();
    assertThat(round.advance(new Moment(110))).isEmpty();
    assertThat(round.advance(new Moment(130))).isEmpty();
    assertThat(round.advance(new Moment(144))).isEmpty();
    assertWallImpactAt(round.advance(new Moment(145)), FRONT_WALL_RIGHT_OF_ZOMBIE);
    assertThat(round.advance(new Moment(200))).isEmpty();
  }

  @Test
  void a_miss_reaching_zombie_and_wall_in_one_frame_hits_the_wall_once() {
    round.advance(START);
    round.shoot(FAR_OFF, START);

    assertWallImpactAt(round.advance(new Moment(200)), FRONT_WALL_RIGHT_OF_ZOMBIE);
  }

  @Test
  void a_hit_does_not_reach_the_wall() {
    round.advance(START);
    round.shoot(BODY_ONLY, START);

    assertThat(round.advance(START.plus(FLIGHT_TIME))).containsExactly(impact(Sound.BODY_IMPACT));
    assertThat(round.advance(new Moment(400))).isEmpty();
  }

  @Test
  void bullets_still_flying_when_the_round_ends_never_hit_the_wall() {
    killZombies(4);
    Moment lastShot = latest.plus(RESPAWN_DELAY);
    round.advance(lastShot);
    round.shoot(FAR_OFF, lastShot);
    round.shoot(STRAIGHT_AHEAD, lastShot);

    assertThat(round.advance(lastShot.plus(FLIGHT_TIME)))
        .containsExactly(impact(Sound.HEADSHOT), impact(Sound.ZOMBIE_DEATH));
    assertThat(round.isOver()).isTrue();
    assertThat(round.advance(lastShot.plus(new Milliseconds(145)))).isEmpty();
  }

  @Test
  void a_wall_impact_does_not_count_as_a_hit() {
    round.advance(START);
    round.shoot(FAR_OFF, START);
    assertWallImpactAt(round.advance(new Moment(145)), FRONT_WALL_RIGHT_OF_ZOMBIE);
    latest = new Moment(145);
    killZombies(5);

    assertThat(round.statistics())
        .isEqualTo(new RoundStatistics(5, new Milliseconds(25_645), 6, 5, 5));
  }

  @Test
  void a_bullet_arriving_after_the_lethal_impact_hits_nothing() {
    round.advance(START);
    round.shoot(STRAIGHT_AHEAD, new Moment(0));
    round.shoot(STRAIGHT_AHEAD, new Moment(50));

    assertThat(round.advance(new Moment(100)))
        .containsExactly(impact(Sound.HEADSHOT), impact(Sound.ZOMBIE_DEATH));
    assertThat(round.advance(new Moment(150))).isEmpty();
    assertWallImpactAt(round.advance(new Moment(175)), FRONT_WALL_CENTER);
  }

  @Test
  void a_new_zombie_appears_five_seconds_after_the_lethal_impact() {
    round.advance(START);
    Moment shot = new Moment(1000);
    round.shoot(STRAIGHT_AHEAD, shot);
    Moment death = shot.plus(FLIGHT_TIME);
    round.advance(death);

    assertThat(round.advance(death.plus(new Milliseconds(4999)))).isEmpty();
    assertThat(round.advance(death.plus(RESPAWN_DELAY)))
        .containsExactly(
            SoundCue.at(Sound.ZOMBIE_MOAN_1, ZOMBIE_SPOT),
            SoundCue.at(Sound.ZOMBIE_SHUFFLE_1, ZOMBIE_SPOT));
  }

  @Test
  void a_bullet_without_a_target_hits_the_wall() {
    round.advance(START);
    round.shoot(STRAIGHT_AHEAD, START);
    Moment death = START.plus(FLIGHT_TIME);
    round.advance(death);

    assertThat(round.shoot(STRAIGHT_AHEAD, new Moment(200)))
        .containsExactly(SoundCue.atListener(Sound.PISTOL_SHOT));
    assertThat(round.advance(new Moment(324))).isEmpty();
    assertWallImpactAt(round.advance(new Moment(325)), FRONT_WALL_CENTER);
    round.advance(death.plus(RESPAWN_DELAY));
    assertThat(round.advance(death.plus(RESPAWN_DELAY).plus(FLIGHT_TIME))).isEmpty();
  }

  @Test
  void an_empty_magazine_only_clicks() {
    for (int round = 0; round < 15; round++) {
      this.round.shoot(FAR_OFF, START);
    }

    assertThat(round.shoot(FAR_OFF, START))
        .containsExactly(SoundCue.atListener(Sound.PISTOL_EMPTY));
  }

  @Test
  void reloading_is_heard_and_silences_the_trigger() {
    round.shoot(FAR_OFF, START);

    assertThat(round.reload(START)).containsExactly(SoundCue.atListener(Sound.PISTOL_RELOAD));
    assertThat(round.shoot(FAR_OFF, START)).isEmpty();
    assertThat(round.reload(START)).isEmpty();
  }

  @Test
  void reloading_a_full_magazine_only_clicks() {
    assertThat(round.reload(START)).containsExactly(SoundCue.atListener(Sound.PISTOL_EMPTY));
  }

  @Test
  void is_over_after_five_kills() {
    killZombies(4);
    assertThat(round.isOver()).isFalse();

    killZombies(1);
    assertThat(round.isOver()).isTrue();
  }

  @Test
  void is_over_only_with_the_fifth_lethal_impact() {
    killZombies(4);
    Moment lastShot = latest.plus(RESPAWN_DELAY);
    round.advance(lastShot);
    round.shoot(STRAIGHT_AHEAD, lastShot);

    assertThat(round.isOver()).isFalse();
    assertThatThrownBy(round::statistics).isInstanceOf(IllegalStateException.class);

    round.advance(lastShot.plus(new Milliseconds(99)));
    assertThat(round.isOver()).isFalse();

    round.advance(lastShot.plus(FLIGHT_TIME));
    assertThat(round.isOver()).isTrue();
  }

  @Test
  void falls_silent_when_over() {
    killZombies(5);

    assertThat(round.advance(new Moment(60_000))).isEmpty();
    assertThatThrownBy(() -> round.shoot(STRAIGHT_AHEAD, new Moment(60_000)))
        .isInstanceOf(IllegalStateException.class);
    assertThatThrownBy(() -> round.reload(new Moment(60_000)))
        .isInstanceOf(IllegalStateException.class);
  }

  @Test
  void counts_shots_when_fired_and_hits_when_they_land() {
    round.shoot(FAR_OFF, new Moment(500));
    round.shoot(BODY_ONLY, new Moment(1000));
    round.advance(new Moment(1100));
    round.shoot(STRAIGHT_AHEAD, new Moment(1500));
    round.shoot(STRAIGHT_AHEAD, new Moment(1550));
    latest = new Moment(1650);
    round.advance(latest);
    round.reload(new Moment(2000));
    killZombies(4);

    assertThat(round.statistics())
        .isEqualTo(new RoundStatistics(5, new Milliseconds(22_050), 8, 6, 5));
  }

  @Test
  void has_no_statistics_before_it_is_over() {
    assertThatThrownBy(round::statistics).isInstanceOf(IllegalStateException.class);
  }

  private static void assertWallImpactAt(List<SoundCue> cues, Position wallHit) {
    assertThat(cues)
        .singleElement()
        .satisfies(cue -> {
          assertThat(cue.sound()).isEqualTo(Sound.WALL_IMPACT);
          Position source = cue.source().orElseThrow();
          assertThat(source.rightMeters()).isCloseTo(wallHit.rightMeters(), within(1e-3));
          assertThat(source.aheadMeters()).isCloseTo(wallHit.aheadMeters(), within(1e-3));
        });
  }

  private static SoundCue impact(Sound sound) {
    return SoundCue.at(sound, ZOMBIE_SPOT);
  }

  private void killZombies(int count) {
    for (int kill = 0; kill < count; kill++) {
      Moment shot = latest.plus(RESPAWN_DELAY);
      round.advance(shot);
      round.shoot(STRAIGHT_AHEAD, shot);
      latest = shot.plus(FLIGHT_TIME);
      round.advance(latest);
    }
  }
}
