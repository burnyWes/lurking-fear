package lurkingfear.game.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.within;

import org.junit.jupiter.api.Test;

class LateralSpanTest {

  private static final Distance TWO_METERS = new Distance(2);
  private static final Distance TEN_METERS = new Distance(10);

  @Test
  void a_centered_span_reaches_half_its_width_to_either_side() {
    assertThat(LateralSpan.centered(0.6)).isEqualTo(new LateralSpan(-0.3, 0.3));
  }

  @Test
  void a_span_around_a_point_reaches_half_its_width_around_it() {
    LateralSpan span = LateralSpan.around(0.43, 0.14);

    assertThat(span.leftMeters()).isCloseTo(0.36, within(1e-12));
    assertThat(span.rightMeters()).isCloseTo(0.5, within(1e-12));
  }

  @Test
  void covers_the_aim_errors_pointing_at_it() {
    double edgeAtTwoMeters = Math.toDegrees(Math.atan2(0.3, 2));
    LateralSpan body = LateralSpan.centered(0.6);

    assertThat(body.covers(new Angle(edgeAtTwoMeters), TWO_METERS, 0)).isTrue();
    assertThat(body.covers(new Angle(-edgeAtTwoMeters), TWO_METERS, 0)).isTrue();
    assertThat(body.covers(new Angle(edgeAtTwoMeters + 0.01), TWO_METERS, 0)).isFalse();
  }

  @Test
  void looks_narrower_farther_away() {
    LateralSpan body = LateralSpan.centered(0.6);

    assertThat(body.covers(new Angle(5), TWO_METERS, 0)).isTrue();
    assertThat(body.covers(new Angle(5), TEN_METERS, 0)).isFalse();
  }

  @Test
  void a_spread_widens_it_on_both_sides() {
    LateralSpan body = LateralSpan.centered(0.6);

    assertThat(body.covers(new Angle(4.5), new Distance(9.5), 3)).isTrue();
    assertThat(body.covers(new Angle(-4.5), new Distance(9.5), 3)).isTrue();
    assertThat(body.covers(new Angle(5), new Distance(9.5), 3)).isFalse();
  }

  @Test
  void an_offset_span_is_covered_only_on_its_side() {
    LateralSpan head = LateralSpan.around(0.43, 0.14);

    assertThat(head.covers(new Angle(Math.toDegrees(Math.atan2(0.43, 2))), TWO_METERS, 0)).isTrue();
    assertThat(head.covers(new Angle(0), TWO_METERS, 0)).isFalse();
    assertThat(head.covers(new Angle(-12), TWO_METERS, 0)).isFalse();
  }

  @Test
  void rejects_a_span_ending_left_of_its_start() {
    assertThatThrownBy(() -> new LateralSpan(0.1, -0.1))
        .isInstanceOf(IllegalArgumentException.class);
  }
}
