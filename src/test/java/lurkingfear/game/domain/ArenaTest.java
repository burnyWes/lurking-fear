package lurkingfear.game.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.within;

import org.junit.jupiter.api.Test;

class ArenaTest {

  private static final Position PLAYER_SPOT = new Position(1.5, 0.5);

  private final Arena tutorial = Arena.tutorial();

  @Test
  void tutorial_arena_is_a_corridor_three_tiles_wide_and_twenty_deep() {
    assertThat(tutorial.contains(new Tile(0, 0))).isTrue();
    assertThat(tutorial.contains(new Tile(2, 19))).isTrue();
    assertThat(tutorial.contains(new Tile(3, 1))).isFalse();
    assertThat(tutorial.contains(new Tile(1, 20))).isFalse();
  }

  @Test
  void bottom_and_top_middle_tiles_lie_in_the_middle_column() {
    assertThat(tutorial.bottomMiddle()).isEqualTo(new Tile(1, 0));
    assertThat(tutorial.topMiddle()).isEqualTo(new Tile(1, 19));
  }

  @Test
  void tile_centers_are_one_meter_apart() {
    assertThat(tutorial.centerOf(new Tile(0, 0))).isEqualTo(new Position(0.5, 0.5));
    assertThat(tutorial.centerOf(new Tile(1, 2))).isEqualTo(new Position(1.5, 2.5));
  }

  @Test
  void a_shot_straight_ahead_hits_the_front_wall() {
    assertWallHit(new Angle(0), new Position(1.5, 20.0));
  }

  @Test
  void a_shot_backwards_hits_the_back_wall() {
    assertWallHit(new Angle(180), new Position(1.5, 0.0));
  }

  @Test
  void a_shot_to_the_right_hits_the_right_wall() {
    assertWallHit(new Angle(90), new Position(3.0, 0.5));
  }

  @Test
  void a_shot_to_the_left_hits_the_left_wall() {
    assertWallHit(new Angle(-90), new Position(0.0, 0.5));
  }

  @Test
  void a_shot_thirty_degrees_right_hits_the_right_wall_three_meters_away() {
    assertWallHit(new Angle(30), new Position(3.0, 3.098));
  }

  @Test
  void a_shot_into_the_corner_hits_the_corner() {
    Angle intoFrontRightCorner = new Angle(Math.toDegrees(Math.atan2(1.5, 19.5)));

    assertWallHit(intoFrontRightCorner, new Position(3.0, 20.0));
  }

  @Test
  void rejects_shots_from_outside_the_arena() {
    assertThatThrownBy(() -> tutorial.wallHitFrom(new Position(3.5, 0.5), new Angle(0)))
        .isInstanceOf(IllegalArgumentException.class);
  }

  private void assertWallHit(Angle aim, Position expected) {
    Position wallHit = tutorial.wallHitFrom(PLAYER_SPOT, aim);

    assertThat(wallHit.rightMeters()).isCloseTo(expected.rightMeters(), within(1e-3));
    assertThat(wallHit.aheadMeters()).isCloseTo(expected.aheadMeters(), within(1e-3));
  }

  @Test
  void rejects_tiles_outside_the_arena() {
    assertThatThrownBy(() -> tutorial.centerOf(new Tile(3, 0)))
        .isInstanceOf(IllegalArgumentException.class);
  }

  @Test
  void needs_at_least_one_tile() {
    assertThatThrownBy(() -> new Arena(0, 3)).isInstanceOf(IllegalArgumentException.class);
  }

  @Test
  void arcade_arena_has_twenty_by_twenty_tiles() {
    Arena arcade = Arena.arcade();

    assertThat(arcade.contains(new Tile(19, 19))).isTrue();
    assertThat(arcade.contains(new Tile(20, 0))).isFalse();
    assertThat(arcade.contains(new Tile(0, 20))).isFalse();
  }

  @Test
  void the_middle_of_the_arcade_arena_lies_ten_meters_in() {
    assertThat(Arena.arcade().middle()).isEqualTo(new Position(10, 10));
  }

  @Test
  void the_edge_spot_straight_ahead_lies_half_a_meter_before_the_front_wall() {
    assertEdgeSpot(new Angle(0), new Position(10, 19.5));
  }

  @Test
  void the_edge_spots_to_the_sides_and_behind_lie_half_a_meter_before_their_walls() {
    assertEdgeSpot(new Angle(90), new Position(19.5, 10));
    assertEdgeSpot(new Angle(180), new Position(10, 0.5));
    assertEdgeSpot(new Angle(-90), new Position(0.5, 10));
  }

  @Test
  void the_edge_spot_in_the_corner_lies_half_a_meter_before_the_corner() {
    Arena arcade = Arena.arcade();

    Position spot = arcade.edgeSpotFacing(arcade.middle(), new Angle(45));

    assertEdgeSpot(new Angle(45), new Position(19.646, 19.646));
    assertThat(arcade.middle().distanceTo(spot).meters()).isCloseTo(13.642, within(1e-3));
  }

  @Test
  void a_slanted_edge_spot_keeps_its_direction_half_a_meter_before_the_wall_hit() {
    Arena arcade = Arena.arcade();
    Angle slanted = new Angle(30);

    Position spot = arcade.edgeSpotFacing(arcade.middle(), slanted);

    assertThat(arcade.middle().bearingTo(spot).degrees()).isCloseTo(30, within(1e-9));
    assertThat(spot.distanceTo(arcade.wallHitFrom(arcade.middle(), slanted)).meters())
        .isCloseTo(0.5, within(1e-9));
  }

  @Test
  void a_push_in_the_open_carries_the_full_distance_away_from_the_pusher() {
    Arena arcade = Arena.arcade();

    Position pushed = arcade.pushedAway(arcade.middle(), new Position(10, 15), new Distance(1.5));

    assertThat(pushed).isEqualTo(new Position(10, 16.5));
  }

  @Test
  void a_push_stops_half_a_meter_before_the_wall() {
    Arena arcade = Arena.arcade();

    Position pushed = arcade.pushedAway(arcade.middle(), new Position(10, 19), new Distance(1.5));

    assertThat(pushed.rightMeters()).isCloseTo(10, within(1e-9));
    assertThat(pushed.aheadMeters()).isCloseTo(19.5, within(1e-9));
  }

  @Test
  void a_push_half_a_meter_before_the_wall_moves_nothing() {
    Arena arcade = Arena.arcade();
    Position atTheEdge = new Position(10, 19.5);

    assertThat(arcade.pushedAway(arcade.middle(), atTheEdge, new Distance(1.5)))
        .isEqualTo(atTheEdge);
  }

  @Test
  void a_push_into_the_corner_stops_at_the_edge_spot_on_its_line() {
    Arena arcade = Arena.arcade();

    Position pushed = arcade.pushedAway(arcade.middle(), new Position(19, 19), new Distance(1.5));

    assertThat(pushed.rightMeters()).isCloseTo(19.646, within(1e-3));
    assertThat(pushed.aheadMeters()).isCloseTo(19.646, within(1e-3));
  }

  private static void assertEdgeSpot(Angle direction, Position expected) {
    Arena arcade = Arena.arcade();

    Position spot = arcade.edgeSpotFacing(arcade.middle(), direction);

    assertThat(spot.rightMeters()).isCloseTo(expected.rightMeters(), within(1e-3));
    assertThat(spot.aheadMeters()).isCloseTo(expected.aheadMeters(), within(1e-3));
  }

  @Test
  void a_shot_straight_ahead_from_the_arcade_middle_hits_the_front_wall() {
    Arena arcade = Arena.arcade();

    Position wallHit = arcade.wallHitFrom(arcade.middle(), new Angle(0));

    assertThat(wallHit.rightMeters()).isCloseTo(10, within(1e-3));
    assertThat(wallHit.aheadMeters()).isCloseTo(20, within(1e-3));
  }
}
