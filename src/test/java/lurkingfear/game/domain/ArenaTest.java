package lurkingfear.game.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.tuple;
import static org.assertj.core.api.Assertions.within;

import java.util.ArrayDeque;
import java.util.Collections;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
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
    assertThatThrownBy(() -> Arena.rectangle(0, 3)).isInstanceOf(IllegalArgumentException.class);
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

  @Test
  void story_level_one_is_drawn_from_its_map() {
    Arena level = Arena.storyLevelOne();

    long floorTiles =
        java.util.stream.IntStream.range(0, 10)
            .boxed()
            .flatMap(column ->
                java.util.stream.IntStream.range(0, 10).mapToObj(row -> new Tile(column, row)))
            .filter(level::contains)
            .count();
    assertThat(floorTiles).isEqualTo(26);
    assertThat(level.obstacles()).hasSize(8);
    assertThat(level.barrierAt(new Tile(5, 7))).contains(Barrier.MEDIUM);
    assertThat(level.barrierAt(new Tile(8, 9))).contains(Barrier.SMALL);
    assertThat(level.contains(new Tile(6, 7))).isTrue();
    assertThat(level.contains(new Tile(7, 4))).isFalse();
    assertThat(level.contains(new Tile(8, 1))).isTrue();
    assertThat(level.tileMarked(TileMark.PLAYER)).isEqualTo(new Tile(7, 9));
    assertThat(level.tilesMarked(TileMark.ZOMBIE)).containsExactly(new Tile(0, 0));
    assertThat(level.tileMarked(TileMark.EXIT)).isEqualTo(new Tile(0, 1));
  }

  @Test
  void several_zombies_may_be_drawn_and_are_listed_from_the_top_row_and_left_to_right() {
    Arena arena = Arena.drawn(List.of("Z0Z", "0P0", "Z0E"));

    assertThat(arena.tilesMarked(TileMark.ZOMBIE))
        .containsExactly(new Tile(0, 2), new Tile(2, 2), new Tile(0, 0));
    assertThat(arena.tilesMarked(TileMark.PLAYER)).containsExactly(new Tile(1, 1));
    assertThat(Arena.drawn(List.of("P0")).tilesMarked(TileMark.ZOMBIE)).isEmpty();
  }

  @Test
  void the_player_and_the_exit_may_be_drawn_only_once() {
    assertThatThrownBy(() -> Arena.drawn(List.of("P0P")))
        .isInstanceOf(IllegalArgumentException.class);
    assertThatThrownBy(() -> Arena.drawn(List.of("E0E")))
        .isInstanceOf(IllegalArgumentException.class);
  }

  @Test
  void a_single_tile_cannot_be_asked_for_a_mark_drawn_several_times() {
    Arena arena = Arena.drawn(List.of("Z0Z"));

    assertThatThrownBy(() -> arena.tileMarked(TileMark.ZOMBIE))
        .isInstanceOf(IllegalArgumentException.class);
  }

  @Test
  void story_level_two_is_drawn_from_its_map() {
    Arena level = Arena.storyLevelTwo();

    assertThat(floorOf(level)).containsExactlyInAnyOrderElementsOf(floorDrawnIn(LEVEL_TWO_MAP));
    assertThat(level.tileMarked(TileMark.PLAYER)).isEqualTo(new Tile(1, 2));
    assertThat(level.tileMarked(TileMark.EXIT)).isEqualTo(new Tile(3, 11));
    assertThat(level.tilesMarked(TileMark.ZOMBIE))
        .containsExactly(new Tile(6, 11), new Tile(11, 9), new Tile(2, 4));
  }

  @Test
  void every_tile_of_level_two_can_be_reached_from_the_start() {
    Arena level = Arena.storyLevelTwo();

    assertThat(reachableFrom(level, level.tileMarked(TileMark.PLAYER)))
        .containsExactlyInAnyOrderElementsOf(floorOf(level));
  }

  @Test
  void level_two_has_seven_windows_eight_neon_tubes_and_three_drips() {
    assertThat(Arena.storyLevelTwo().fixtures())
        .containsExactlyInAnyOrder(
            Fixture.window(new Tile(6, 12), WallFace.Side.NORTH),
            Fixture.window(new Tile(9, 12), WallFace.Side.EAST),
            Fixture.window(new Tile(11, 8), WallFace.Side.EAST),
            Fixture.window(new Tile(11, 4), WallFace.Side.EAST),
            Fixture.window(new Tile(9, 0), WallFace.Side.EAST),
            Fixture.window(new Tile(1, 0), WallFace.Side.SOUTH),
            Fixture.window(new Tile(5, 0), WallFace.Side.SOUTH),
            Fixture.neonTube(new Tile(7, 12)),
            Fixture.neonTube(new Tile(9, 11)),
            Fixture.neonTube(new Tile(9, 8)),
            Fixture.neonTube(new Tile(5, 4)),
            Fixture.neonTube(new Tile(8, 4)),
            Fixture.neonTube(new Tile(9, 2)),
            Fixture.neonTube(new Tile(3, 0)),
            Fixture.neonTube(new Tile(7, 0)),
            Fixture.drip(new Tile(11, 6)),
            Fixture.drip(new Tile(2, 4)),
            Fixture.drip(new Tile(2, 1)));
  }

  private static final List<String> LEVEL_TWO_MAP =
      List.of(
          "   0000000",
          "   E  Z  0",
          "         0",
          "        000Z",
          "        0000",
          "        0000",
          "        0  0",
          "        0  0",
          "  Z000000000",
          "         0",
          " P       0",
          "000      0",
          " 000000000");

  private static Set<Tile> floorDrawnIn(List<String> rowsFromTop) {
    Set<Tile> floor = new HashSet<>();
    for (int line = 0; line < rowsFromTop.size(); line++) {
      String drawn = rowsFromTop.get(line);
      for (int column = 0; column < drawn.length(); column++) {
        if (drawn.charAt(column) != ' ') {
          floor.add(new Tile(column, rowsFromTop.size() - 1 - line));
        }
      }
    }
    return floor;
  }

  private static Set<Tile> floorOf(Arena arena) {
    Set<Tile> floor = new HashSet<>();
    for (int column = 0; column < 30; column++) {
      for (int row = 0; row < 30; row++) {
        Tile tile = new Tile(column, row);
        if (arena.contains(tile)) {
          floor.add(tile);
        }
      }
    }
    return floor;
  }

  private static Set<Tile> reachableFrom(Arena arena, Tile start) {
    Set<Tile> reached = new HashSet<>(Set.of(start));
    Deque<Tile> frontier = new ArrayDeque<>(List.of(start));
    while (!frontier.isEmpty()) {
      Tile current = frontier.remove();
      for (WallFace.Side side : WallFace.Side.values()) {
        int column = current.column() + side.rightward();
        int row = current.row() + side.ahead();
        if (column < 0 || row < 0) {
          continue;
        }
        Tile neighbor = new Tile(column, row);
        if (arena.contains(neighbor) && reached.add(neighbor)) {
          frontier.add(neighbor);
        }
      }
    }
    return reached;
  }

  @Test
  void a_shot_ends_at_an_inner_wall() {
    Arena level = BareLevelOne.ARENA;

    Position wallHit = level.wallHitFrom(new Position(7.5, 9.5), new Angle(180));

    assertThat(wallHit.rightMeters()).isCloseTo(7.5, within(1e-9));
    assertThat(wallHit.aheadMeters()).isCloseTo(5, within(1e-9));
  }

  @Test
  void walking_stops_a_tenth_of_a_meter_before_a_wall_and_reports_the_block() {
    Arena level = BareLevelOne.ARENA;

    Stride stride = level.walk(new Position(7.5, 9.5), new Angle(180), new Distance(5));

    assertThat(stride.reached().rightMeters()).isCloseTo(7.5, within(1e-9));
    assertThat(stride.reached().aheadMeters()).isCloseTo(5.1, within(1e-9));
    assertThat(stride.blocked()).isTrue();
    assertThat(stride.headOn()).isTrue();
  }

  @Test
  void walking_in_the_open_is_not_blocked() {
    Stride stride =
        BareLevelOne.ARENA.walk(new Position(7.5, 9.5), new Angle(180), new Distance(1));

    assertThat(stride.reached().rightMeters()).isCloseTo(7.5, within(1e-9));
    assertThat(stride.reached().aheadMeters()).isCloseTo(8.5, within(1e-9));
    assertThat(stride.blocked()).isFalse();
    assertThat(stride.headOn()).isFalse();
  }

  @Test
  void walking_slanted_in_the_corridor_slides_along_the_wall() {
    Stride stride =
        BareLevelOne.ARENA.walk(new Position(8.5, 4.5), new Angle(200), new Distance(2));

    assertThat(stride.reached().rightMeters()).isCloseTo(8.1, within(1e-9));
    assertThat(stride.reached().aheadMeters())
        .isCloseTo(4.5 - 2 * Math.cos(Math.toRadians(20)), within(1e-9));
    assertThat(stride.blocked()).isTrue();
    assertThat(stride.headOn()).isFalse();
  }

  @Test
  void walking_against_a_wall_at_exactly_forty_five_degrees_runs_into_it_head_on() {
    Stride stride =
        BareLevelOne.ARENA.walk(new Position(7.5, 6), new Angle(-135), new Distance(1.3));

    assertThat(stride.reached().aheadMeters()).isCloseTo(5.1, within(1e-9));
    assertThat(stride.headOn()).isTrue();
  }

  @Test
  void walking_against_a_wall_at_exactly_forty_five_degrees_to_the_west_runs_into_it_head_on() {
    Stride stride =
        BareLevelOne.ARENA.walk(new Position(6.5, 6), new Angle(135), new Distance(1.3));

    assertThat(stride.reached().aheadMeters()).isCloseTo(5.1, within(1e-9));
    assertThat(stride.headOn()).isTrue();
  }

  @Test
  void walking_into_a_corner_runs_into_it_head_on() {
    Stride stride =
        BareLevelOne.ARENA.walk(new Position(7.5, 9.5), new Angle(-135), new Distance(8));

    assertThat(stride.reached().rightMeters()).isCloseTo(5.1, within(1e-9));
    assertThat(stride.reached().aheadMeters()).isCloseTo(5.1, within(1e-9));
    assertThat(stride.headOn()).isTrue();
  }

  @Test
  void moving_with_a_wider_clearance_stops_that_far_before_the_wall() {
    Stride stride =
        BareLevelOne.ARENA.move(
            new Position(7.5, 9.5), new Angle(180), new Distance(5), new Distance(0.2));

    assertThat(stride.reached().rightMeters()).isCloseTo(7.5, within(1e-9));
    assertThat(stride.reached().aheadMeters()).isCloseTo(5.2, within(1e-9));
    assertThat(stride.blocked()).isTrue();
  }

  @Test
  void moving_slanted_with_a_wider_clearance_slides_along_the_wall() {
    Stride stride =
        BareLevelOne.ARENA.move(
            new Position(8.5, 4.5), new Angle(200), new Distance(2), new Distance(0.2));

    assertThat(stride.reached().rightMeters()).isCloseTo(8.2, within(1e-9));
    assertThat(stride.reached().aheadMeters())
        .isCloseTo(4.5 - 2 * Math.cos(Math.toRadians(20)), within(1e-9));
    assertThat(stride.blocked()).isTrue();
  }

  @Test
  void walking_does_not_slip_through_a_corner() {
    Stride stride =
        BareLevelOne.ARENA.walk(new Position(8.5, 1.5), new Angle(-135), new Distance(1.5));

    assertThat(stride.reached().rightMeters()).isCloseTo(8.1, within(1e-9));
    assertThat(stride.blocked()).isTrue();
  }

  @Test
  void the_walls_beside_the_corridor_hum_at_about_thirty_percent() {
    List<WallHum> hums = BareLevelOne.ARENA.wallHumsAround(new Position(8.5, 2.5));

    assertThat(hums)
        .extracting(WallHum::source)
        .containsExactlyInAnyOrder(new Position(8, 2.5), new Position(9, 2.5));
    assertThat(hums)
        .allSatisfy(hum -> assertThat(hum.loudness().fraction()).isCloseTo(0.309, within(1e-3)));
    assertThat(hums)
        .allSatisfy(hum -> assertThat(hum.nearness().fraction()).isCloseTo(0.556, within(1e-3)));
  }

  @Test
  void walls_one_meter_away_or_farther_stay_silent() {
    assertThat(Arena.arcade().wallHumsAround(new Position(10, 1))).isEmpty();
    assertThat(Arena.arcade().wallHumsAround(new Position(10, 1.5))).isEmpty();

    List<WallHum> hums = Arena.arcade().wallHumsAround(new Position(10, 0.7));

    assertThat(hums).extracting(WallHum::source).containsExactly(new Position(10, 0));
    assertThat(hums.getFirst().loudness().fraction())
        .isCloseTo((0.3 / 0.9) * (0.3 / 0.9), within(1e-9));
    assertThat(hums.getFirst().nearness().fraction()).isCloseTo(0.3 / 0.9, within(1e-9));
  }

  @Test
  void a_wall_hidden_behind_another_wall_does_not_hum() {
    Arena arena = Arena.drawn(List.of("0 0", "000"));

    List<WallHum> hums = arena.wallHumsAround(new Position(0.5, 1.5));

    assertThat(hums)
        .extracting(WallHum::source)
        .contains(new Position(1, 1.5))
        .doesNotContain(new Position(2, 1.5));
  }

  @Test
  void a_shove_in_the_open_carries_the_full_distance_away_from_the_pusher() {
    Arena arcade = Arena.arcade();

    Stride shoved = arcade.shoved(arcade.middle(), new Position(10, 15), new Distance(1.5));

    assertThat(shoved).isEqualTo(new Stride(new Position(10, 16.5), false, false));
  }

  @Test
  void a_shove_stops_three_tenths_of_a_meter_before_the_wall() {
    Arena arcade = Arena.arcade();

    Stride shoved = arcade.shoved(arcade.middle(), new Position(10, 19), new Distance(1.5));

    assertThat(shoved.reached().rightMeters()).isCloseTo(10, within(1e-9));
    assertThat(shoved.reached().aheadMeters()).isCloseTo(19.7, within(1e-9));
    assertThat(shoved.blocked()).isTrue();
  }

  @Test
  void a_slanted_shove_slides_down_the_corridor() {
    Stride shoved =
        BareLevelOne.ARENA.shoved(new Position(8.3, 5.5), new Position(8.5, 3.5), new Distance(3));

    assertThat(shoved.reached().rightMeters()).isCloseTo(8.7, within(1e-9));
    assertThat(shoved.reached().aheadMeters()).isLessThan(0.6);
    assertThat(shoved.blocked()).isTrue();
  }

  @Test
  void a_shove_ends_at_the_far_wall_and_never_around_the_corner() {
    Stride shoved =
        BareLevelOne.ARENA.shoved(new Position(8.7, 2.5), new Position(8.5, 1.5), new Distance(3));

    assertThat(shoved.reached().rightMeters()).isCloseTo(8.3, within(1e-9));
    assertThat(shoved.reached().aheadMeters()).isCloseTo(0.3, within(1e-9));
    assertThat(shoved.blocked()).isTrue();
  }

  @Test
  void the_sight_is_always_clear_in_a_rectangle() {
    Arena arcade = Arena.arcade();

    assertThat(arcade.canSee(new Position(0.5, 0.5), new Position(19.5, 19.5))).isTrue();
    assertThat(arcade.canSee(new Position(3, 17), new Position(12, 1))).isTrue();
  }

  @Test
  void walls_block_the_sight_in_level_one() {
    Arena level = BareLevelOne.ARENA;
    Position zombie = new Position(0.5, 0.5);

    assertThat(level.canSee(new Position(7.5, 9.5), zombie)).isFalse();
    assertThat(level.canSee(new Position(8.5, 0.5), zombie)).isTrue();
  }

  @Test
  void the_next_waypoint_is_the_goal_itself_when_it_can_be_seen() {
    Arena level = BareLevelOne.ARENA;

    assertThat(level.nextWaypoint(new Position(8.5, 0.5), new Position(0.5, 0.5)))
        .isEqualTo(new Position(0.5, 0.5));
  }

  @Test
  void the_next_waypoint_around_walls_is_the_farthest_corner_in_sight() {
    Arena level = BareLevelOne.ARENA;

    assertThat(level.nextWaypoint(new Position(0.5, 0.5), new Position(7.5, 9.5)))
        .isEqualTo(new Position(8.5, 0.5));
  }

  @Test
  void the_next_waypoint_from_the_corridor_takes_the_shortcut_into_the_room() {
    Arena level = BareLevelOne.ARENA;

    Position corridor = new Position(8.5, 2.5);

    Position waypoint = level.nextWaypoint(corridor, new Position(5.5, 9.5));

    assertThat(waypoint.aheadMeters()).isGreaterThan(5);
    assertThat(level.canSee(corridor, waypoint)).isTrue();
  }

  @Test
  void level_one_has_five_windows_seven_neon_tubes_and_one_drip() {
    assertThat(Arena.storyLevelOne().fixtures())
        .containsExactlyInAnyOrder(
            Fixture.window(new Tile(6, 9), WallFace.Side.NORTH),
            Fixture.window(new Tile(8, 7), WallFace.Side.EAST),
            Fixture.window(new Tile(8, 2), WallFace.Side.EAST),
            Fixture.window(new Tile(2, 0), WallFace.Side.SOUTH),
            Fixture.window(new Tile(6, 0), WallFace.Side.SOUTH),
            Fixture.neonTube(new Tile(6, 8)),
            Fixture.neonTube(new Tile(7, 8)),
            Fixture.neonTube(new Tile(6, 6)),
            Fixture.neonTube(new Tile(7, 6)),
            Fixture.neonTube(new Tile(8, 1)),
            Fixture.neonTube(new Tile(4, 0)),
            Fixture.neonTube(new Tile(0, 0)),
            Fixture.drip(new Tile(8, 0)));
  }

  @Test
  void the_tutorial_and_the_arcade_have_no_fixtures() {
    assertThat(Arena.tutorial().fixtures()).isEmpty();
    assertThat(Arena.arcade().fixtures()).isEmpty();
  }

  @Test
  void a_window_needs_a_wall_behind_it_and_floor_before_it() {
    Arena corridor = Arena.drawn(List.of("00", "0"));

    assertThat(
            corridor
                .withFixtures(List.of(Fixture.window(new Tile(0, 1), WallFace.Side.NORTH)))
                .fixtures())
        .hasSize(1);
    assertThatThrownBy(() ->
            corridor.withFixtures(List.of(Fixture.window(new Tile(0, 0), WallFace.Side.NORTH))))
        .isInstanceOf(IllegalArgumentException.class);
    assertThatThrownBy(() ->
            corridor.withFixtures(List.of(Fixture.window(new Tile(1, 0), WallFace.Side.EAST))))
        .isInstanceOf(IllegalArgumentException.class);
    assertThatThrownBy(() ->
            corridor.withFixtures(List.of(new Fixture(FixtureKind.WINDOW, new Position(0.5, 0.5)))))
        .isInstanceOf(IllegalArgumentException.class);
  }

  @Test
  void neon_tubes_and_drips_hang_above_the_floor() {
    Arena corridor = Arena.drawn(List.of("00", "0"));

    assertThatThrownBy(() -> corridor.withFixtures(List.of(Fixture.neonTube(new Tile(1, 0)))))
        .isInstanceOf(IllegalArgumentException.class);
    assertThatThrownBy(() -> corridor.withFixtures(List.of(Fixture.drip(new Tile(1, 0)))))
        .isInstanceOf(IllegalArgumentException.class);
  }

  @Test
  void a_window_in_the_same_room_is_in_sight() {
    Fixture window = Fixture.window(new Tile(1, 2), WallFace.Side.NORTH);
    Arena rooms = twoRoomsWith(window);

    assertThat(rooms.windowsInSightOf(new Position(0.5, 2.5))).containsExactly(window);
  }

  @Test
  void a_window_behind_a_wall_is_out_of_sight() {
    Arena rooms =
        twoRoomsWith(
            Fixture.window(new Tile(1, 2), WallFace.Side.NORTH),
            Fixture.window(new Tile(2, 2), WallFace.Side.EAST));

    assertThat(rooms.windowsInSightOf(new Position(1.5, 0.5))).isEmpty();
  }

  @Test
  void a_window_on_the_west_wall_is_in_sight_from_its_room() {
    Fixture window = Fixture.window(new Tile(0, 0), WallFace.Side.WEST);
    Arena rooms = twoRoomsWith(window);

    assertThat(rooms.windowsInSightOf(new Position(2.5, 0.5))).containsExactly(window);
    assertThat(rooms.windowsInSightOf(new Position(2.5, 2.5))).isEmpty();
  }

  @Test
  void neon_tubes_are_no_windows() {
    Arena rooms = twoRoomsWith(Fixture.neonTube(new Tile(1, 2)));

    assertThat(rooms.windowsInSightOf(new Position(0.5, 2.5))).isEmpty();
  }

  private static Arena twoRoomsWith(Fixture... fixtures) {
    return Arena.drawn(List.of("000", "   ", "000")).withFixtures(List.of(fixtures));
  }

  @Test
  void an_arena_can_be_laid_out_from_any_floor_tiles() {
    Set<Tile> floor = Set.of(new Tile(0, 0), new Tile(1, 0), new Tile(1, 1));

    Arena laidOut = Arena.withFloor(floor);

    assertThat(laidOut.floorTiles()).isEqualTo(floor);
    assertThat(laidOut.contains(new Tile(0, 1))).isFalse();
    assertThat(laidOut).isEqualTo(Arena.drawn(List.of(" 0", "00")));
  }

  @Test
  void walking_distances_lead_around_walls_instead_of_straight_through() {
    Arena horseshoe = Arena.drawn(List.of("000", "0 0", "0 0"));

    var distances = horseshoe.walkingDistancesFrom(new Tile(0, 0));

    assertThat(distances).hasSize(7);
    assertThat(distances.get(new Tile(0, 0))).isZero();
    assertThat(distances.get(new Tile(0, 2))).isEqualTo(2);
    assertThat(distances.get(new Tile(2, 0))).isEqualTo(6);
  }

  @Test
  void walking_distances_leave_out_tiles_out_of_reach() {
    Arena islands = Arena.drawn(List.of("0 0"));

    assertThat(islands.walkingDistancesFrom(new Tile(0, 0))).containsOnlyKeys(new Tile(0, 0));
  }

  @Test
  void room_tiles_belong_to_a_block_of_two_by_two_floor_tiles() {
    Arena arena = Arena.drawn(List.of("000", "000", "000", " 0 "));

    assertThat(arena.roomTiles()).hasSize(9).doesNotContain(new Tile(1, 0));
  }

  @Test
  void a_corridor_one_tile_wide_has_no_room_tiles() {
    assertThat(Arena.drawn(List.of("0000")).roomTiles()).isEmpty();
  }

  @Test
  void the_room_around_a_tile_is_its_connected_room_area() {
    Arena arena = Arena.drawn(List.of("000", "000", "000", " 0 "));

    assertThat(arena.roomAround(new Tile(1, 2)))
        .hasValueSatisfying(room -> assertThat(room).hasSize(9));
    assertThat(arena.roomAround(new Tile(1, 0))).isEmpty();
  }

  @Test
  void a_ray_crosses_the_floor_tiles_up_to_the_wall() {
    Arena corridor = Arena.drawn(List.of("0000"));

    assertThat(corridor.tilesCrossed(new Position(0.5, 0.5), new Angle(90)))
        .containsExactly(new Tile(0, 0), new Tile(1, 0), new Tile(2, 0), new Tile(3, 0));
    assertThat(corridor.tilesCrossed(new Position(0.5, 0.5), new Angle(0)))
        .containsExactly(new Tile(0, 0));
  }

  @Test
  void digits_are_field_tiles_and_one_field_may_span_several_tiles() {
    Arena arena = Arena.drawn(List.of("E0033", "    0", "P1200"));

    assertThat(arena.drawnFields())
        .containsExactly(FieldNumber.of(1), FieldNumber.of(2), FieldNumber.of(3));
    assertThat(arena.fieldTiles(FieldNumber.of(1))).containsExactly(new Tile(1, 0));
    assertThat(arena.fieldTiles(FieldNumber.of(3))).containsExactly(new Tile(3, 2), new Tile(4, 2));
    assertThat(arena.fieldTiles(FieldNumber.of(9))).isEmpty();
    assertThat(arena.contains(new Tile(3, 2))).isTrue();
  }

  @Test
  void zeros_stay_floor_and_blanks_stay_walls_without_any_field() {
    Arena arena = Arena.drawn(List.of("0 0"));

    assertThat(arena.drawnFields()).isEmpty();
    assertThat(arena.contains(new Tile(0, 0))).isTrue();
    assertThat(arena.contains(new Tile(1, 0))).isFalse();
  }

  @Test
  void the_center_of_several_tiles_is_the_middle_of_their_centers() {
    Arena arena = Arena.drawn(List.of("000"));

    assertThat(arena.centerOf(List.of(new Tile(0, 0), new Tile(1, 0))))
        .isEqualTo(new Position(1, 0.5));
    assertThat(arena.centerOf(List.of(new Tile(2, 0)))).isEqualTo(new Position(2.5, 0.5));
  }

  @Test
  void a_center_inside_a_wall_is_rejected() {
    Arena arena = Arena.drawn(List.of("0 0"));

    assertThatThrownBy(() -> arena.centerOf(List.of(new Tile(0, 0), new Tile(2, 0))))
        .isInstanceOf(IllegalArgumentException.class);
  }

  @Test
  void arenas_with_different_fields_differ() {
    assertThat(Arena.drawn(List.of("010"))).isNotEqualTo(Arena.drawn(List.of("020")));
    assertThat(Arena.drawn(List.of("010"))).isEqualTo(Arena.drawn(List.of("010")));
  }

  private static Arena roomAroundA(char obstacle) {
    return Arena.drawn(List.of("000", "0" + obstacle + "0", "000"));
  }

  @Test
  void obstacles_are_no_floor_but_tell_their_barrier() {
    Arena small = roomAroundA('s');
    Arena medium = roomAroundA('m');

    assertThat(small.contains(new Tile(1, 1))).isFalse();
    assertThat(small.barrierAt(new Tile(1, 1))).contains(Barrier.SMALL);
    assertThat(medium.barrierAt(new Tile(1, 1))).contains(Barrier.MEDIUM);
    assertThat(small.barrierAt(new Tile(0, 0))).isEmpty();
    assertThat(small.barrierAt(new Tile(5, 5))).contains(Barrier.WALL);
    assertThat(small.obstacles()).containsExactlyEntriesOf(Map.of(new Tile(1, 1), Barrier.SMALL));
  }

  @Test
  void walking_and_shoving_stop_before_both_kinds_of_obstacles() {
    for (Arena arena : List.of(roomAroundA('s'), roomAroundA('m'))) {
      Stride walked = arena.walk(new Position(1.5, 0.5), new Angle(0), new Distance(1));
      Stride shoved = arena.shoved(new Position(1.5, 0.2), new Position(1.5, 0.5), new Distance(1));

      assertThat(walked.reached().aheadMeters()).isCloseTo(0.9, within(1e-9));
      assertThat(walked.blocked()).isTrue();
      assertThat(shoved.reached().aheadMeters()).isCloseTo(0.7, within(1e-9));
    }
  }

  @Test
  void the_sight_and_shots_pass_a_small_obstacle_but_end_at_a_medium_one() {
    Position south = new Position(1.5, 0.5);
    Position north = new Position(1.5, 2.5);

    assertThat(roomAroundA('s').canSee(south, north)).isTrue();
    assertThat(roomAroundA('m').canSee(south, north)).isFalse();
    assertThat(roomAroundA('s').wallHitFrom(south, new Angle(0))).isEqualTo(new Position(1.5, 3));
    assertThat(roomAroundA('m').wallHitFrom(south, new Angle(0))).isEqualTo(new Position(1.5, 1));
  }

  @Test
  void nobody_walks_straight_through_any_obstacle() {
    Position south = new Position(1.5, 0.5);
    Position north = new Position(1.5, 2.5);

    assertThat(roomAroundA('s').canWalkStraight(south, north)).isFalse();
    assertThat(roomAroundA('m').canWalkStraight(south, north)).isFalse();
    assertThat(roomAroundA('s').canWalkStraight(new Position(0.5, 0.5), new Position(0.5, 2.5)))
        .isTrue();
  }

  @Test
  void the_next_waypoint_leads_around_a_small_obstacle_even_with_the_goal_in_sight() {
    Arena arena = roomAroundA('s');
    Position south = new Position(1.5, 0.5);
    Position north = new Position(1.5, 2.5);

    Position waypoint = arena.nextWaypoint(south, north);

    assertThat(waypoint).isNotEqualTo(north);
    assertThat(arena.canWalkStraight(south, waypoint)).isTrue();
    assertThat(
            arena.barrierAt(new Tile((int) waypoint.rightMeters(), (int) waypoint.aheadMeters())))
        .isEmpty();
  }

  @Test
  void a_spot_inside_a_medium_obstacle_is_in_sight_when_the_sight_ends_at_its_tile() {
    Arena twoShelves = Arena.drawn(List.of("0m0", "0m0", "000"));
    Position south = new Position(1.5, 0.5);

    assertThat(twoShelves.canSee(south, new Position(1.5, 1.5))).isTrue();
    assertThat(twoShelves.canSee(south, new Position(1.5, 2.5))).isFalse();
  }

  @Test
  void obstacles_hum_with_their_barrier_and_a_face_never_mixes_barriers() {
    Arena arena = Arena.drawn(List.of("0sm ", "0000"));

    List<WallHum> northHums =
        arena.wallHumsAround(new Position(2.5, 0.8)).stream()
            .filter(hum -> hum.source().aheadMeters() == 1)
            .toList();

    assertThat(northHums)
        .extracting(WallHum::source, WallHum::barrier)
        .containsExactlyInAnyOrder(
            tuple(new Position(2, 1), Barrier.SMALL),
            tuple(new Position(2.5, 1), Barrier.MEDIUM),
            tuple(new Position(3, 1), Barrier.WALL));
  }

  @Test
  void the_room_around_a_tile_includes_its_obstacles() {
    Arena arena = roomAroundA('m');

    assertThat(arena.roomTiles()).contains(new Tile(1, 1));
    assertThat(arena.roomAround(new Tile(0, 0)))
        .hasValueSatisfying(room -> assertThat(room).hasSize(9).contains(new Tile(1, 1)));
  }

  @Test
  void a_neon_tube_may_hang_above_an_obstacle() {
    assertThat(roomAroundA('s').withFixtures(List.of(Fixture.neonTube(new Tile(1, 1)))).fixtures())
        .hasSize(1);
    assertThat(roomAroundA('m').withFixtures(List.of(Fixture.neonTube(new Tile(1, 1)))).fixtures())
        .hasSize(1);
  }

  @Test
  void drips_on_obstacles_and_windows_between_floor_and_obstacle_are_rejected() {
    Arena arena = roomAroundA('s');

    assertThatThrownBy(() -> arena.withFixtures(List.of(Fixture.drip(new Tile(1, 1)))))
        .isInstanceOf(IllegalArgumentException.class);
    assertThatThrownBy(
            () -> arena.withFixtures(List.of(Fixture.window(new Tile(1, 0), WallFace.Side.NORTH))))
        .isInstanceOf(IllegalArgumentException.class);
  }

  @Test
  void a_window_on_the_outer_wall_behind_an_obstacle_fits() {
    Arena arena = Arena.drawn(List.of("ms", "00"));
    List<Fixture> windows =
        List.of(
            Fixture.window(new Tile(0, 1), WallFace.Side.NORTH),
            Fixture.window(new Tile(0, 1), WallFace.Side.WEST),
            Fixture.window(new Tile(1, 1), WallFace.Side.NORTH),
            Fixture.window(new Tile(1, 1), WallFace.Side.EAST));

    assertThat(arena.withFixtures(windows).fixtures()).containsExactlyElementsOf(windows);
  }

  @Test
  void a_window_behind_a_shelf_is_muffled_and_out_of_sight() {
    Fixture window = Fixture.window(new Tile(0, 1), WallFace.Side.NORTH);
    Arena arena = Arena.drawn(List.of("m", "0")).withFixtures(List.of(window));
    Position listener = new Position(0.5, 0.5);

    assertThat(arena.ambienceAround(listener))
        .singleElement()
        .satisfies(sound -> assertThat(sound.muffled()).isTrue());
    assertThat(arena.windowsInSightOf(listener)).isEmpty();
  }

  @Test
  void a_broken_window_lets_the_open_rain_in_and_is_heard_up_to_twelve_meters() {
    Fixture window = Fixture.window(new Tile(0, 0), WallFace.Side.SOUTH);
    Fixture tube = Fixture.neonTube(new Tile(0, 9));
    Arena arena = Arena.drawn(Collections.nCopies(11, "0")).withFixtures(List.of(window, tube));
    Position tenMetersAway = new Position(0.5, 10);

    assertThat(arena.ambienceAround(tenMetersAway))
        .extracting(AmbientSound::fixture)
        .containsExactly(tube);
    assertThat(arena.ambienceAround(tenMetersAway, Set.of(window)))
        .containsExactly(
            new AmbientSound(
                window,
                Sound.RAIN_OPEN,
                window.loudnessFor(tenMetersAway, new Distance(12)),
                false),
            new AmbientSound(tube, Sound.NEON_HUM, tube.loudnessFor(tenMetersAway), false));
  }

  @Test
  void a_window_behind_a_crate_is_clear_and_in_sight() {
    Fixture window = Fixture.window(new Tile(0, 1), WallFace.Side.NORTH);
    Arena arena = Arena.drawn(List.of("s", "0")).withFixtures(List.of(window));
    Position listener = new Position(0.5, 0.5);

    assertThat(arena.ambienceAround(listener))
        .singleElement()
        .satisfies(sound -> assertThat(sound.muffled()).isFalse());
    assertThat(arena.windowsInSightOf(listener)).containsExactly(window);
  }

  @Test
  void the_obstruction_ahead_tells_the_nearest_barrier_in_the_way_and_its_distance() {
    Arena arena = roomAroundA('s');

    assertThat(arena.obstructionFrom(new Position(1.5, 0.5), new Angle(0)))
        .isEqualTo(new Obstruction(Barrier.SMALL, new Distance(0.5)));
    assertThat(arena.obstructionFrom(new Position(0.5, 0.5), new Angle(0)))
        .isEqualTo(new Obstruction(Barrier.WALL, new Distance(2.5)));
  }

  @Test
  void a_ray_crosses_no_tile_beyond_an_obstacle() {
    assertThat(roomAroundA('s').tilesCrossed(new Position(1.5, 0.5), new Angle(0)))
        .containsExactly(new Tile(1, 0));
  }

  @Test
  void arenas_with_different_obstacles_differ() {
    assertThat(Arena.drawn(List.of("0s0"))).isNotEqualTo(Arena.drawn(List.of("0m0")));
    assertThat(Arena.drawn(List.of("0s0"))).isEqualTo(Arena.drawn(List.of("0s0")));
  }

  @Test
  void the_dog_entrance_is_floor_and_may_be_drawn_only_once() {
    Arena arena = Arena.drawn(List.of("P0H0E"));

    assertThat(arena.contains(new Tile(2, 0))).isTrue();
    assertThat(arena.tileMarked(TileMark.DOG_ENTRANCE)).isEqualTo(new Tile(2, 0));
    assertThatThrownBy(() -> Arena.drawn(List.of("H0H")))
        .isInstanceOf(IllegalArgumentException.class);
  }

  @Test
  void finds_the_window_on_any_edge_of_a_tile() {
    Tile middle = new Tile(1, 1);
    for (WallFace.Side side : WallFace.Side.values()) {
      Fixture window = Fixture.window(middle, side);

      assertThat(lonelyTileWith(window).windowAt(middle)).contains(window);
    }
  }

  @Test
  void a_tile_without_a_window_has_none() {
    Arena arena = lonelyTileWith(Fixture.window(new Tile(1, 1), WallFace.Side.NORTH));

    assertThat(arena.windowAt(new Tile(0, 2))).isEmpty();
    assertThat(Arena.drawn(List.of("000", "000", "000")).windowAt(new Tile(1, 1))).isEmpty();
  }

  private static Arena lonelyTileWith(Fixture window) {
    return Arena.drawn(List.of("0  ", " 0 ", "   ")).withFixtures(List.of(window));
  }

  private static final Fixture INSPECTED_WINDOW =
      Fixture.window(new Tile(1, 3), WallFace.Side.NORTH);

  private static Arena roomWithAChestAndAWindow() {
    return Arena.drawn(List.of("000", "000", "0s0", "000")).withFixtures(List.of(INSPECTED_WINDOW));
  }

  @Test
  void inspects_an_obstacle_straight_ahead_within_half_a_meter() {
    assertThat(roomWithAChestAndAWindow().inspectableAhead(new Position(1.5, 0.6), new Angle(0)))
        .contains(new Inspected.Obstacle(new Tile(1, 1), Barrier.SMALL));
    assertThat(roomWithAChestAndAWindow().inspectableAhead(new Position(1.5, 0.4), new Angle(0)))
        .isEmpty();
  }

  @Test
  void inspects_an_obstacle_twenty_five_degrees_beside_the_facing() {
    Position beforeTheChest = new Position(1.5, 0.6);

    assertThat(roomWithAChestAndAWindow().inspectableAhead(beforeTheChest, new Angle(-25)))
        .contains(new Inspected.Obstacle(new Tile(1, 1), Barrier.SMALL));
    assertThat(roomWithAChestAndAWindow().inspectableAhead(beforeTheChest, new Angle(90)))
        .isEmpty();
  }

  @Test
  void inspects_a_window_up_to_thirty_degrees_beside_the_facing() {
    Position rightOfTheWindow = new Position(2.0, 3.65);

    assertThat(roomWithAChestAndAWindow().inspectableAhead(rightOfTheWindow, new Angle(9)))
        .contains(new Inspected.Window(INSPECTED_WINDOW));
    assertThat(roomWithAChestAndAWindow().inspectableAhead(rightOfTheWindow, new Angle(19)))
        .isEmpty();
  }

  @Test
  void never_inspects_a_wall() {
    assertThat(roomWithAChestAndAWindow().inspectableAhead(new Position(0.5, 3.6), new Angle(-90)))
        .isEmpty();
    assertThat(roomWithAChestAndAWindow().inspectableAhead(new Position(0.5, 3.6), new Angle(0)))
        .isEmpty();
  }

  @Test
  void inspects_a_window_in_the_wall_ahead() {
    assertThat(roomWithAChestAndAWindow().inspectableAhead(new Position(1.5, 3.6), new Angle(0)))
        .contains(new Inspected.Window(INSPECTED_WINDOW));
  }

  @Test
  void of_two_obstacles_the_one_nearer_to_the_facing_answers() {
    Arena twoObstacles = Arena.drawn(List.of("sm", "00"));
    Position between = new Position(0.9, 0.6);

    assertThat(twoObstacles.inspectableAhead(between, new Angle(0)))
        .contains(new Inspected.Obstacle(new Tile(0, 1), Barrier.SMALL));
    assertThat(twoObstacles.inspectableAhead(between, new Angle(20)))
        .contains(new Inspected.Obstacle(new Tile(1, 1), Barrier.MEDIUM));
  }
}
