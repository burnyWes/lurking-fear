package lurkingfear.game.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.within;

import java.util.OptionalDouble;
import org.junit.jupiter.api.Test;

class OrbitTest {

  private static final OptionalDouble NO_TURNAROUND = OptionalDouble.empty();

  @Test
  void the_smallest_orbit_circles_three_meters_out_leftwards_for_a_hundred_degrees() {
    Orbit orbit = Orbit.random(new FixedRandomness(0));

    assertThat(orbit).isEqualTo(new Orbit(new Distance(3), Turn.LEFT, 100, NO_TURNAROUND));
  }

  @Test
  void the_largest_orbit_circles_five_meters_out_rightwards_for_four_hundred_degrees() {
    Orbit orbit = Orbit.random(new FixedRandomness(1));

    assertThat(orbit.radius()).isEqualTo(new Distance(5));
    assertThat(orbit.direction()).isEqualTo(Turn.RIGHT);
    assertThat(orbit.degreesLeft()).isCloseTo(400, within(1e-9));
    assertThat(orbit.degreesBeforeTurnaround()).hasValue(100);
  }

  @Test
  void turns_around_only_in_the_top_quarter_of_chance() {
    Orbit steady = Orbit.random(new FixedRandomness(0.7499));
    Orbit turning = Orbit.random(new FixedRandomness(0.75));

    assertThat(steady.degreesBeforeTurnaround()).isEmpty();
    assertThat(turning.degreesBeforeTurnaround()).hasValue(75);
  }

  @Test
  void counts_down_the_degrees_left_and_ends_at_none() {
    Orbit orbit = new Orbit(new Distance(3), Turn.LEFT, 100, NO_TURNAROUND);

    assertThat(orbit.advancedBy(40).degreesLeft()).isEqualTo(60);
    assertThat(orbit.advancedBy(40).isComplete()).isFalse();
    assertThat(orbit.advancedBy(150).degreesLeft()).isZero();
    assertThat(orbit.advancedBy(150).isComplete()).isTrue();
  }

  @Test
  void stops_next_at_the_turnaround_and_else_at_the_end() {
    Orbit steady = new Orbit(new Distance(3), Turn.LEFT, 100, NO_TURNAROUND);
    Orbit turning = new Orbit(new Distance(3), Turn.LEFT, 100, OptionalDouble.of(30));

    assertThat(steady.degreesUntilNextStop()).isEqualTo(100);
    assertThat(turning.degreesUntilNextStop()).isEqualTo(30);
  }

  @Test
  void first_uses_up_the_degrees_before_the_turnaround() {
    Orbit orbit = new Orbit(new Distance(3), Turn.LEFT, 100, OptionalDouble.of(30));

    Orbit halfway = orbit.advancedBy(20);
    Orbit atTurnaround = orbit.advancedBy(50);

    assertThat(halfway.degreesBeforeTurnaround()).hasValue(10);
    assertThat(halfway.isTurnaroundDue()).isFalse();
    assertThat(atTurnaround.degreesBeforeTurnaround()).hasValue(0);
    assertThat(atTurnaround.isTurnaroundDue()).isTrue();
    assertThat(atTurnaround.degreesLeft()).isEqualTo(100);
    assertThat(atTurnaround.isComplete()).isFalse();
  }

  @Test
  void turning_around_reverses_the_direction_for_the_whole_sweep_once() {
    Orbit orbit = new Orbit(new Distance(3), Turn.LEFT, 100, OptionalDouble.of(0));

    Orbit turned = orbit.turnedAround();

    assertThat(turned).isEqualTo(new Orbit(new Distance(3), Turn.RIGHT, 100, NO_TURNAROUND));
    assertThat(turned.isTurnaroundDue()).isFalse();
    assertThat(new Orbit(new Distance(3), Turn.RIGHT, 100, OptionalDouble.of(0)).turnedAround())
        .extracting(Orbit::direction)
        .isEqualTo(Turn.LEFT);
  }

  @Test
  void turns_clockwise_rightwards_and_counterclockwise_leftwards() {
    assertThat(new Orbit(new Distance(3), Turn.RIGHT, 100, NO_TURNAROUND).turnedBy(10))
        .isEqualTo(10);
    assertThat(new Orbit(new Distance(3), Turn.LEFT, 100, NO_TURNAROUND).turnedBy(10))
        .isEqualTo(-10);
  }

  @Test
  void rejects_less_than_nothing_left() {
    assertThatThrownBy(() -> new Orbit(new Distance(3), Turn.LEFT, -1, NO_TURNAROUND))
        .isInstanceOf(IllegalArgumentException.class);
    assertThatThrownBy(() -> new Orbit(new Distance(3), Turn.LEFT, 100, OptionalDouble.of(-1)))
        .isInstanceOf(IllegalArgumentException.class);
  }

  @Test
  void reversing_on_a_wall_keeps_the_sweep_and_any_planned_turnaround() {
    Orbit orbit = new Orbit(new Distance(3), Turn.LEFT, 100, OptionalDouble.of(30));

    Orbit reversed = orbit.reversed();

    assertThat(reversed)
        .isEqualTo(new Orbit(new Distance(3), Turn.RIGHT, 100, OptionalDouble.of(30)));
    assertThat(reversed.reversed().direction()).isEqualTo(Turn.LEFT);
  }
}
