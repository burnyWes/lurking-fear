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

  @Test
  void goes_a_given_distance_towards_a_target() {
    Position moved = new Position(10, 19.5).towards(new Position(10, 10), new Distance(1));

    assertThat(moved).isEqualTo(new Position(10, 18.5));
  }

  @Test
  void goes_diagonally_along_the_straight_line() {
    Position start = new Position(0, 0);
    Position target = new Position(3, 4);

    Position moved = start.towards(target, new Distance(2.5));

    assertThat(moved.rightMeters()).isCloseTo(1.5, within(1e-9));
    assertThat(moved.aheadMeters()).isCloseTo(2, within(1e-9));
  }

  @Test
  void stops_at_the_target_instead_of_overshooting() {
    assertThat(player.towards(new Position(1.5, 2.5), new Distance(5)))
        .isEqualTo(new Position(1.5, 2.5));
  }

  @Test
  void stays_put_when_already_at_the_target() {
    assertThat(player.towards(player, new Distance(1))).isEqualTo(player);
  }

  @Test
  void steps_back_along_the_line_away_from_another_position() {
    assertThat(new Position(10, 10.5).awayFrom(new Position(10, 10), new Distance(3)))
        .isEqualTo(new Position(10, 13.5));
  }

  @Test
  void steps_back_diagonally_away_from_another_position() {
    Position moved = new Position(3, 4).awayFrom(new Position(0, 0), new Distance(5));

    assertThat(moved.rightMeters()).isCloseTo(6, within(1e-9));
    assertThat(moved.aheadMeters()).isCloseTo(8, within(1e-9));
  }

  @Test
  void steps_ahead_in_a_given_direction() {
    Position stepped = new Position(10, 10).ahead(new Angle(90), new Distance(2));

    assertThat(stepped.rightMeters()).isCloseTo(12, within(1e-9));
    assertThat(stepped.aheadMeters()).isCloseTo(10, within(1e-9));
  }

  @Test
  void turns_around_a_center_clockwise_for_positive_degrees() {
    Position turned = new Position(10, 13).aroundBy(new Position(10, 10), 90);

    assertThat(turned.rightMeters()).isCloseTo(13, within(1e-9));
    assertThat(turned.aheadMeters()).isCloseTo(10, within(1e-9));
  }

  @Test
  void turns_around_a_center_counterclockwise_for_negative_degrees() {
    Position turned = new Position(10, 13).aroundBy(new Position(10, 10), -90);

    assertThat(turned.rightMeters()).isCloseTo(7, within(1e-9));
    assertThat(turned.aheadMeters()).isCloseTo(10, within(1e-9));
  }

  @Test
  void the_nearest_point_on_a_segment_lies_square_to_it() {
    Position beside = new Position(2, 1);

    Position nearest = beside.nearestPointOn(new Position(0, 0), new Position(4, 0));

    assertThat(nearest).isEqualTo(new Position(2, 0));
    assertThat(beside.distanceToSegment(new Position(0, 0), new Position(4, 0)))
        .isEqualTo(new Distance(1));
  }

  @Test
  void beyond_its_ends_the_nearest_point_of_a_segment_is_the_end() {
    Position ahead = new Position(7, 4);

    assertThat(ahead.nearestPointOn(new Position(0, 0), new Position(4, 0)))
        .isEqualTo(new Position(4, 0));
    assertThat(ahead.distanceToSegment(new Position(0, 0), new Position(4, 0)))
        .isEqualTo(new Distance(5));
  }

  @Test
  void a_segment_without_length_is_its_start() {
    assertThat(player.nearestPointOn(new Position(3, 4), new Position(3, 4)))
        .isEqualTo(new Position(3, 4));
  }
}
