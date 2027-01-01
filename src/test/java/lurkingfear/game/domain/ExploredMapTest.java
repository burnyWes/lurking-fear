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
}
