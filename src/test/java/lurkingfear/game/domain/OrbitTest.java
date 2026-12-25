package lurkingfear.game.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.within;

import org.junit.jupiter.api.Test;

class OrbitTest {

  @Test
  void the_smallest_orbit_circles_three_meters_out_leftwards_for_a_hundred_degrees() {
    Orbit orbit = Orbit.random(new FixedRandomness(0));

    assertThat(orbit).isEqualTo(new Orbit(new Distance(3), Turn.LEFT, 100));
  }

  @Test
  void the_largest_orbit_circles_five_meters_out_rightwards_for_four_hundred_degrees() {
    Orbit orbit = Orbit.random(new FixedRandomness(1));

    assertThat(orbit.radius()).isEqualTo(new Distance(5));
    assertThat(orbit.direction()).isEqualTo(Turn.RIGHT);
    assertThat(orbit.degreesLeft()).isCloseTo(400, within(1e-9));
  }

  @Test
  void counts_down_the_degrees_left_and_ends_at_none() {
    Orbit orbit = new Orbit(new Distance(3), Turn.LEFT, 100);

    assertThat(orbit.advancedBy(40).degreesLeft()).isEqualTo(60);
    assertThat(orbit.advancedBy(40).isComplete()).isFalse();
    assertThat(orbit.advancedBy(150).degreesLeft()).isZero();
    assertThat(orbit.advancedBy(150).isComplete()).isTrue();
  }

  @Test
  void turns_clockwise_rightwards_and_counterclockwise_leftwards() {
    assertThat(new Orbit(new Distance(3), Turn.RIGHT, 100).turnedBy(10)).isEqualTo(10);
    assertThat(new Orbit(new Distance(3), Turn.LEFT, 100).turnedBy(10)).isEqualTo(-10);
  }

  @Test
  void rejects_less_than_nothing_left() {
    assertThatThrownBy(() -> new Orbit(new Distance(3), Turn.LEFT, -1))
        .isInstanceOf(IllegalArgumentException.class);
  }
}
