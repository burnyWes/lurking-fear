package lurkingfear.game.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.Test;

class ExploredMapTest {

  private static final Arena NORTHWARD_CORRIDOR = Arena.drawn(List.of("0", "0", "0", "0"));
  private static final Arena EASTWARD_CORRIDOR = Arena.drawn(List.of("0000"));

  @Test
  void standing_in_a_corridor_reveals_the_tile_and_its_straight_floor_neighbors() {
    ExploredMap map = new ExploredMap(NORTHWARD_CORRIDOR, Optional.empty());

    map.reveal(new Tile(0, 1));

    assertThat(map.revealedFloor())
        .containsExactlyInAnyOrder(new Tile(0, 0), new Tile(0, 1), new Tile(0, 2));
  }

  @Test
  void a_diagonal_with_floor_in_between_is_revealed_as_in_a_room_corner() {
    ExploredMap map = new ExploredMap(Arena.drawn(List.of("00", "00")), Optional.empty());

    map.reveal(new Tile(0, 0));

    assertThat(map.revealedFloor()).contains(new Tile(1, 1));
  }

  @Test
  void a_diagonal_behind_a_wall_corner_stays_hidden() {
    ExploredMap map = new ExploredMap(Arena.drawn(List.of(" 0", "0 ")), Optional.empty());

    map.reveal(new Tile(0, 0));

    assertThat(map.revealedFloor()).containsExactly(new Tile(0, 0));
  }

  @Test
  void wall_lines_run_between_revealed_floor_and_wall_including_the_arena_edge() {
    ExploredMap map = new ExploredMap(Arena.drawn(List.of("00")), Optional.empty());

    map.reveal(new Tile(0, 0));

    assertThat(map.wallLines())
        .containsExactlyInAnyOrder(
            line(0, 1, 1, 1),
            line(0, 0, 1, 0),
            line(0, 0, 0, 1),
            line(1, 1, 2, 1),
            line(2, 0, 2, 1),
            line(1, 0, 2, 0));
  }

  @Test
  void no_wall_line_runs_towards_unknown_floor() {
    ExploredMap map = new ExploredMap(NORTHWARD_CORRIDOR, Optional.empty());

    map.reveal(new Tile(0, 0));

    assertThat(map.wallLines()).doesNotContain(line(0, 2, 1, 2)).contains(line(0, 0, 1, 0));
  }

  @Test
  void the_exit_appears_once_its_tile_is_revealed() {
    ExploredMap map = new ExploredMap(EASTWARD_CORRIDOR, Optional.of(new Tile(3, 0)));

    map.reveal(new Tile(0, 0));
    assertThat(map.revealedExit()).isEmpty();

    map.reveal(new Tile(2, 0));
    assertThat(map.revealedExit()).contains(new Tile(3, 0));
  }

  @Test
  void the_bounds_enclose_exactly_the_revealed_tiles() {
    ExploredMap map = new ExploredMap(EASTWARD_CORRIDOR, Optional.empty());

    map.reveal(new Tile(0, 0));

    assertThat(map.bounds()).isEqualTo(new TileBounds(0, 0, 1, 0));
  }

  @Test
  void the_picture_holds_what_is_revealed_with_player_facing_and_view() {
    ExploredMap map = new ExploredMap(EASTWARD_CORRIDOR, Optional.of(new Tile(1, 0)));
    map.reveal(new Tile(0, 0));
    MapView view = MapView.standard().centeredOn(new Position(0.5, 0.5));

    MapPicture picture = map.picture(new Position(0.5, 0.5), new Angle(90), view);

    assertThat(picture.floor()).isEqualTo(map.revealedFloor());
    assertThat(picture.walls()).isEqualTo(map.wallLines());
    assertThat(picture.exit()).contains(new Tile(1, 0));
    assertThat(picture.player()).isEqualTo(new Position(0.5, 0.5));
    assertThat(picture.facing()).isEqualTo(new Angle(90));
    assertThat(picture.view()).isEqualTo(view);
  }

  @Test
  void the_exploration_is_the_share_of_revealed_floor_tiles() {
    ExploredMap map = new ExploredMap(Arena.drawn(List.of("000000")), Optional.empty());

    map.reveal(new Tile(1, 0));
    assertThat(map.exploration()).isEqualTo(Share.of(3, 6));

    map.reveal(new Tile(4, 0));
    assertThat(map.exploration()).isEqualTo(new Share(1.0));
  }

  private static WallLine line(int fromRight, int fromAhead, int toRight, int toAhead) {
    return new WallLine(new Position(fromRight, fromAhead), new Position(toRight, toAhead));
  }

  @Test
  void the_picture_shows_only_the_revealed_tiles_of_the_goal() {
    ExploredMap map = new ExploredMap(Arena.drawn(List.of("000000")), Optional.empty());
    map.reveal(new Tile(0, 0));
    map.reveal(new Tile(1, 0));

    MapPicture picture =
        map.picture(
            new Position(0.5, 0.5),
            new Angle(90),
            MapView.standard(),
            Set.of(new Tile(2, 0), new Tile(3, 0)));

    assertThat(picture.goal()).containsExactly(new Tile(2, 0));
    assertThat(map.picture(new Position(0.5, 0.5), new Angle(90), MapView.standard()).goal())
        .isEmpty();
  }

  private static final Arena ROOM_WITH_A_CRATE = Arena.drawn(List.of("000", "0s0", "000"));

  @Test
  void standing_next_to_an_obstacle_reveals_it_apart_from_the_floor() {
    ExploredMap map = new ExploredMap(ROOM_WITH_A_CRATE, Optional.empty());

    map.reveal(new Tile(1, 0));

    assertThat(map.obstacles()).containsExactly(new Tile(1, 1));
    assertThat(map.revealedFloor()).doesNotContain(new Tile(1, 1));
  }

  @Test
  void the_exploration_counts_only_the_floor() {
    ExploredMap map = new ExploredMap(ROOM_WITH_A_CRATE, Optional.empty());

    map.reveal(new Tile(1, 0));
    map.reveal(new Tile(1, 2));

    assertThat(map.exploration()).isEqualTo(new Share(1.0));
  }

  @Test
  void no_wall_line_runs_between_floor_and_obstacle_but_one_between_obstacle_and_wall() {
    ExploredMap map = new ExploredMap(Arena.drawn(List.of("0s")), Optional.empty());

    map.reveal(new Tile(0, 0));

    assertThat(map.wallLines())
        .doesNotContain(line(1, 0, 1, 1))
        .contains(line(2, 0, 2, 1), line(1, 1, 2, 1), line(1, 0, 2, 0));
  }

  @Test
  void the_picture_holds_the_revealed_obstacles() {
    ExploredMap map = new ExploredMap(ROOM_WITH_A_CRATE, Optional.empty());
    map.reveal(new Tile(1, 0));

    MapPicture picture = map.picture(new Position(1.5, 0.5), new Angle(0), MapView.standard());

    assertThat(picture.obstacles()).containsExactly(new Tile(1, 1));
  }

  @Test
  void the_wall_reading_names_the_nearest_barrier_in_the_way_with_its_kind() {
    ExploredMap map = new ExploredMap(Arena.storyObstacleTest(), Optional.empty());
    map.reveal(new Tile(2, 1));

    List<WallReading> walls =
        map.surroundingsOf(new Position(2.5, 1.5), new Angle(0), DirectionStyle.COMPASS).walls();

    assertThat(walls.get(0).obstruction())
        .contains(new Obstruction(Barrier.SMALL, new Distance(0.5)));
    assertThat(walls.get(2).obstruction())
        .contains(new Obstruction(Barrier.WALL, new Distance(1.5)));
  }

  @Test
  void a_room_with_an_obstacle_is_one_room_of_full_size_once_all_is_revealed() {
    ExploredMap map = new ExploredMap(ROOM_WITH_A_CRATE, Optional.empty());
    map.reveal(new Tile(1, 0));
    map.reveal(new Tile(1, 2));

    Place place =
        map.surroundingsOf(new Position(1.5, 0.5), new Angle(0), DirectionStyle.COMPASS).place();

    assertThat(place).isEqualTo(new Place.Room(Optional.of(new RoomSize(3, 3)), List.of()));
  }

  @Test
  void the_picture_shows_only_the_revealed_tiles_of_the_find_areas() {
    ExploredMap map = new ExploredMap(Arena.drawn(List.of("000000")), Optional.empty());
    map.reveal(new Tile(0, 0));

    MapPicture picture =
        map.picture(
            new Position(0.5, 0.5),
            new Angle(90),
            MapView.standard(),
            Set.of(),
            List.of(Set.of(new Tile(1, 0), new Tile(2, 0)), Set.of(new Tile(4, 0))));

    assertThat(picture.findAreas()).containsExactly(new Tile(1, 0));
  }

  @Test
  void the_surroundings_name_the_revealed_find_areas_nearest_first() {
    ExploredMap map = new ExploredMap(Arena.drawn(List.of("0000000000")), Optional.empty());
    map.reveal(new Tile(0, 0));
    map.reveal(new Tile(5, 0));
    Position player = new Position(0.5, 0.5);

    Surroundings surroundings =
        map.surroundingsOf(
            player,
            new Angle(90),
            DirectionStyle.COMPASS,
            Set.of(),
            List.of(
                Set.of(new Tile(0, 0), new Tile(1, 0)),
                Set.of(new Tile(6, 0), new Tile(7, 0)),
                Set.of(new Tile(4, 0)),
                Set.of(new Tile(9, 0))));

    assertThat(surroundings.standingInFindArea()).isTrue();
    assertThat(surroundings.findAreas())
        .containsExactly(
            new TargetReading(player.bearingTo(new Position(4.5, 0.5)), new Distance(4)),
            new TargetReading(player.bearingTo(new Position(6.5, 0.5)), new Distance(6)));
  }

  @Test
  void the_surroundings_measure_find_areas_to_their_nearest_floor_not_to_an_obstacle() {
    ExploredMap map = new ExploredMap(Arena.drawn(List.of("0s000")), Optional.empty());
    map.reveal(new Tile(0, 0));
    map.reveal(new Tile(3, 0));
    Position player = new Position(0.5, 0.5);

    Surroundings surroundings =
        map.surroundingsOf(
            player,
            new Angle(90),
            DirectionStyle.COMPASS,
            Set.of(),
            List.of(Set.of(new Tile(1, 0), new Tile(2, 0)), Set.of(new Tile(1, 0))));

    assertThat(surroundings.findAreas())
        .containsExactly(
            new TargetReading(player.bearingTo(new Position(2.5, 0.5)), new Distance(2)));
  }

  @Test
  void the_surroundings_know_no_find_area_where_none_is_revealed() {
    ExploredMap map = new ExploredMap(Arena.drawn(List.of("000000")), Optional.empty());
    map.reveal(new Tile(0, 0));

    Surroundings surroundings =
        map.surroundingsOf(
            new Position(0.5, 0.5),
            new Angle(90),
            DirectionStyle.COMPASS,
            Set.of(),
            List.of(Set.of(new Tile(4, 0))));

    assertThat(surroundings.standingInFindArea()).isFalse();
    assertThat(surroundings.findAreas()).isEmpty();
  }

  @Test
  void counts_only_find_areas_revealed_at_least_in_part() {
    ExploredMap map = new ExploredMap(Arena.drawn(List.of("000000")), Optional.empty());
    map.reveal(new Tile(0, 0));

    assertThat(
            map.revealedOf(List.of(Set.of(new Tile(1, 0), new Tile(2, 0)), Set.of(new Tile(4, 0)))))
        .containsExactly(Set.of(new Tile(1, 0)));
  }
}
