package lurkingfear.game.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

class TutorialRoundTest {

  private static final Moment START = new Moment(0);
  private static final Position ZOMBIE_SPOT = new Position(1.5, 2.5);
  private static final Angle STRAIGHT_AHEAD = new Angle(0);
  private static final Angle BODY_ONLY = new Angle(5);
  private static final Angle FAR_OFF = new Angle(30);
  private static final Milliseconds RESPAWN_DELAY = new Milliseconds(5000);
  private static final Milliseconds AFTER_THE_SHOT = new Milliseconds(100);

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
  void a_well_aimed_shot_is_a_lethal_headshot() {
    assertThat(round.shoot(STRAIGHT_AHEAD, START))
        .containsExactly(
            SoundCue.atListener(Sound.PISTOL_SHOT),
            impact(Sound.HEADSHOT),
            impact(Sound.ZOMBIE_DEATH));
  }

  @Test
  void the_third_body_hit_kills() {
    assertThat(round.shoot(BODY_ONLY, START))
        .containsExactly(SoundCue.atListener(Sound.PISTOL_SHOT), impact(Sound.BODY_IMPACT));
    round.shoot(BODY_ONLY, START);

    assertThat(round.shoot(BODY_ONLY, START))
        .containsExactly(
            SoundCue.atListener(Sound.PISTOL_SHOT),
            impact(Sound.BODY_IMPACT),
            impact(Sound.ZOMBIE_DEATH));
  }

  @Test
  void a_miss_is_heard_only_as_the_shot() {
    assertThat(round.shoot(FAR_OFF, START)).containsExactly(SoundCue.atListener(Sound.PISTOL_SHOT));
  }

  @Test
  void a_new_zombie_appears_five_seconds_after_a_death() {
    round.advance(START);
    Moment death = new Moment(1000);
    round.shoot(STRAIGHT_AHEAD, death);

    assertThat(round.advance(death.plus(new Milliseconds(4999)))).isEmpty();
    assertThat(round.advance(death.plus(RESPAWN_DELAY)))
        .containsExactly(
            SoundCue.at(Sound.ZOMBIE_MOAN_1, ZOMBIE_SPOT),
            SoundCue.at(Sound.ZOMBIE_SHUFFLE_1, ZOMBIE_SPOT));
  }

  @Test
  void shots_into_the_empty_arena_hit_nothing() {
    round.shoot(STRAIGHT_AHEAD, START);

    assertThat(round.shoot(STRAIGHT_AHEAD, START))
        .containsExactly(SoundCue.atListener(Sound.PISTOL_SHOT));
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
  void falls_silent_when_over() {
    killZombies(5);

    assertThat(round.advance(new Moment(60_000))).isEmpty();
    assertThatThrownBy(() -> round.shoot(STRAIGHT_AHEAD, new Moment(60_000)))
        .isInstanceOf(IllegalStateException.class);
    assertThatThrownBy(() -> round.reload(new Moment(60_000)))
        .isInstanceOf(IllegalStateException.class);
  }

  @Test
  void counts_time_shots_hits_and_headshots() {
    round.shoot(FAR_OFF, new Moment(500));
    round.shoot(BODY_ONLY, new Moment(1000));
    round.shoot(STRAIGHT_AHEAD, new Moment(1500));
    round.shoot(STRAIGHT_AHEAD, new Moment(2000));
    round.reload(new Moment(2000));
    killZombies(4);

    assertThat(round.statistics())
        .isEqualTo(new RoundStatistics(5, new Milliseconds(21_500), 8, 6, 5));
  }

  @Test
  void has_no_statistics_before_it_is_over() {
    assertThatThrownBy(round::statistics).isInstanceOf(IllegalStateException.class);
  }

  private static SoundCue impact(Sound sound) {
    return SoundCue.at(sound, ZOMBIE_SPOT).delayedBy(AFTER_THE_SHOT);
  }

  private void killZombies(int count) {
    for (int kill = 0; kill < count; kill++) {
      latest = latest.plus(RESPAWN_DELAY);
      round.advance(latest);
      round.shoot(STRAIGHT_AHEAD, latest);
    }
  }
}
