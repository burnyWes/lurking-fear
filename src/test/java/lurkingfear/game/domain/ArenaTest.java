package lurkingfear.game.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.within;

import org.junit.jupiter.api.Test;

class ArenaTest {

  private static final Position PLAYER_SPOT = new Position(1.5, 0.5);

  private final Arena tutorial = Arena.tutorial();

  @Test
  void tutorial_arena_has_three_by_three_tiles() {
    assertThat(tutorial.contains(new Tile(0, 0))).isTrue();
    assertThat(tutorial.contains(new Tile(2, 2))).isTrue();
    assertThat(tutorial.contains(new Tile(3, 1))).isFalse();
    assertThat(tutorial.contains(new Tile(1, 3))).isFalse();
  }

  @Test
  void bottom_and_top_middle_tiles_lie_in_the_middle_column() {
    assertThat(tutorial.bottomMiddle()).isEqualTo(new Tile(1, 0));
    assertThat(tutorial.topMiddle()).isEqualTo(new Tile(1, 2));
  }

  @Test
  void tile_centers_are_one_meter_apart() {
    assertThat(tutorial.centerOf(new Tile(0, 0))).isEqualTo(new Position(0.5, 0.5));
    assertThat(tutorial.centerOf(new Tile(1, 2))).isEqualTo(new Position(1.5, 2.5));
  }

  @Test
  void a_shot_straight_ahead_hits_the_front_wall() {
    assertWallHit(new Angle(0), new Position(1.5, 3.0));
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
  void a_shot_thirty_degrees_right_hits_the_front_wall_right_of_center() {
    assertWallHit(new Angle(30), new Position(2.943, 3.0));
  }

  @Test
  void a_shot_into_the_corner_hits_the_corner() {
    Angle intoFrontRightCorner = new Angle(Math.toDegrees(Math.atan2(1.5, 2.5)));

    assertWallHit(intoFrontRightCorner, new Position(3.0, 3.0));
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
  void the_front_edge_straight_ahead_lies_in_the_center_of_the_last_row() {
    Arena arcade = Arena.arcade();

    assertThat(arcade.frontEdgeStraightAheadOf(arcade.middle())).isEqualTo(new Position(10, 19.5));
  }

  @Test
  void a_shot_straight_ahead_from_the_arcade_middle_hits_the_front_wall() {
    Arena arcade = Arena.arcade();

    Position wallHit = arcade.wallHitFrom(arcade.middle(), new Angle(0));

    assertThat(wallHit.rightMeters()).isCloseTo(10, within(1e-3));
    assertThat(wallHit.aheadMeters()).isCloseTo(20, within(1e-3));
  }
}
