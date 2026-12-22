package lurkingfear.game.domain;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class ShotOutcomeTest {

  private static final Distance TWO_METERS = new Distance(2);

  @Test
  void dead_center_is_critical() {
    assertThat(ShotOutcome.judge(new Angle(0), TWO_METERS)).isEqualTo(ShotOutcome.CRITICAL);
  }

  @Test
  void head_covers_about_three_degrees_at_two_meters() {
    assertThat(ShotOutcome.judge(new Angle(2.8), TWO_METERS)).isEqualTo(ShotOutcome.CRITICAL);
    assertThat(ShotOutcome.judge(new Angle(-2.8), TWO_METERS)).isEqualTo(ShotOutcome.CRITICAL);
    assertThat(ShotOutcome.judge(new Angle(2.9), TWO_METERS)).isEqualTo(ShotOutcome.HIT);
  }

  @Test
  void body_covers_about_eight_and_a_half_degrees_at_two_meters() {
    assertThat(ShotOutcome.judge(new Angle(8.5), TWO_METERS)).isEqualTo(ShotOutcome.HIT);
    assertThat(ShotOutcome.judge(new Angle(-8.5), TWO_METERS)).isEqualTo(ShotOutcome.HIT);
    assertThat(ShotOutcome.judge(new Angle(8.6), TWO_METERS)).isEqualTo(ShotOutcome.MISS);
  }

  @Test
  void farther_targets_are_narrower() {
    Distance tenMeters = new Distance(10);

    assertThat(ShotOutcome.judge(new Angle(0.6), tenMeters)).isEqualTo(ShotOutcome.HIT);
    assertThat(ShotOutcome.judge(new Angle(1.8), tenMeters)).isEqualTo(ShotOutcome.MISS);
  }

  @Test
  void only_a_miss_is_no_hit() {
    assertThat(ShotOutcome.MISS.isHit()).isFalse();
    assertThat(ShotOutcome.HIT.isHit()).isTrue();
    assertThat(ShotOutcome.CRITICAL.isHit()).isTrue();
  }
}
