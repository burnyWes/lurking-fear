package lurkingfear.game.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

import org.junit.jupiter.api.Test;

class PositionTest {

  private final Position player = new Position(1.5, 0.5);

  @Test
  void measures_straight_line_distance() {
    assertThat(player.distanceTo(new Position(1.5, 2.5))).isEqualTo(new Distance(2));
    assertThat(player.distanceTo(new Position(4.5, 4.5)).meters()).isCloseTo(5, within(1e-9));
  }

  @Test
  void bearing_straight_ahead_is_zero() {
    assertThat(player.bearingTo(new Position(1.5, 2.5)).degrees()).isCloseTo(0, within(1e-9));
  }

  @Test
  void bearing_to_the_right_is_positive() {
    assertThat(player.bearingTo(new Position(2.5, 0.5)).degrees()).isCloseTo(90, within(1e-9));
    assertThat(player.bearingTo(new Position(2.5, 1.5)).degrees()).isCloseTo(45, within(1e-9));
  }

  @Test
  void bearing_to_the_left_is_negative_and_behind_is_half_turn() {
    assertThat(player.bearingTo(new Position(0.5, 0.5)).degrees()).isCloseTo(-90, within(1e-9));
    assertThat(player.bearingTo(new Position(1.5, -0.5)).degrees()).isCloseTo(180, within(1e-9));
  }
}
