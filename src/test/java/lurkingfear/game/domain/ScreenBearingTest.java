package lurkingfear.game.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

import org.junit.jupiter.api.Test;

class ScreenBearingTest {

  private static final Position ORIGIN = new Position(0, 0);
  private static final Heading NORTH = new Heading(new Angle(0));

  @Test
  void straight_ahead_lies_in_the_middle_of_the_screen() {
    assertThat(bearingAt(0).share()).isEqualTo(0.5);
  }

  @Test
  void the_left_and_right_side_lie_on_the_screen_edges() {
    assertThat(bearingAt(-90).share()).isCloseTo(0.0, within(1e-9));
    assertThat(bearingAt(90).share()).isCloseTo(1.0, within(1e-9));
  }

  @Test
  void half_way_to_the_right_lies_half_way_to_the_right_edge() {
    assertThat(bearingAt(45).share()).isCloseTo(0.75, within(1e-9));
  }

  @Test
  void slightly_behind_stays_on_the_edge() {
    assertThat(bearingAt(100).share()).isEqualTo(1.0);
    assertThat(bearingAt(-100).share()).isEqualTo(0.0);
  }

  @Test
  void the_visibility_is_full_up_to_the_side_and_fades_out_until_110_degrees() {
    assertThat(bearingAt(0).visibility()).isEqualTo(1.0);
    assertThat(bearingAt(90).visibility()).isCloseTo(1.0, within(1e-9));
    assertThat(bearingAt(100).visibility()).isCloseTo(0.5, within(1e-9));
    assertThat(bearingAt(-100).visibility()).isCloseTo(0.5, within(1e-9));
    assertThat(bearingAt(110).visibility()).isCloseTo(0.0, within(1e-9));
    assertThat(bearingAt(180).visibility()).isEqualTo(0.0);
  }

  @Test
  void the_bearing_counts_from_the_heading() {
    assertThat(ScreenBearing.of(ORIGIN, targetAt(90), new Heading(new Angle(90))).share())
        .isCloseTo(0.5, within(1e-9));
  }

  private static ScreenBearing bearingAt(double degrees) {
    return ScreenBearing.of(ORIGIN, targetAt(degrees), NORTH);
  }

  private static Position targetAt(double degrees) {
    return ORIGIN.ahead(new Angle(degrees), new Distance(2));
  }
}
