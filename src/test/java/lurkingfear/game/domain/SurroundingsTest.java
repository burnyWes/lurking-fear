package lurkingfear.game.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.Test;

class SurroundingsTest {

  private static final Angle NORTH = new Angle(0);
  private static final Angle EAST = new Angle(90);
  private static final Angle SOUTH = new Angle(180);
  private static final Arena SHORT_CORRIDOR = Arena.drawn(List.of("0", "0", "0"));

  @Test
  void the_facing_is_named_by_its_compass_sector() {
    ExploredMap map = revealedAround(SHORT_CORRIDOR, new Tile(0, 1));

    Surroundings surroundings =
        map.surroundingsOf(new Position(0.5, 1.5), new Angle(30), DirectionStyle.COMPASS);

    assertThat(surroundings.facing()).isEqualTo(CompassDirection.NORTH_EAST);
  }

  @Test
  void walls_are_measured_north_east_south_and_west_to_the_half_meter() {
    ExploredMap map = revealedAround(SHORT_CORRIDOR, new Tile(0, 1));

    List<WallReading> walls =
        map.surroundingsOf(new Position(0.5, 1.7), NORTH, DirectionStyle.COMPASS).walls();

    assertThat(walls)
        .extracting(WallReading::direction)
        .containsExactly(NORTH, EAST, SOUTH, new Angle(-90));
    assertThat(walls.get(0).distance()).contains(new Distance(1.5));
    assertThat(walls.get(1).distance()).contains(new Distance(0.5));
    assertThat(walls.get(2).distance()).contains(new Distance(1.5));
  }

  @Test
  void a_wall_close_by_is_at_least_half_a_meter_away() {
    ExploredMap map = revealedAround(SHORT_CORRIDOR, new Tile(0, 1));

    List<WallReading> walls =
        map.surroundingsOf(new Position(0.5, 2.9), NORTH, DirectionStyle.COMPASS).walls();

    assertThat(walls.get(0).distance()).contains(new Distance(0.5));
  }

  @Test
  void a_wall_behind_an_unrevealed_tile_is_unknown() {
    ExploredMap map = revealedAround(Arena.drawn(List.of("0", "0", "0", "0", "0")), new Tile(0, 0));

    List<WallReading> walls =
        map.surroundingsOf(new Position(0.5, 0.5), NORTH, DirectionStyle.COMPASS).walls();

    assertThat(walls.get(0).distance()).isEmpty();
    assertThat(walls.get(2).distance()).contains(new Distance(0.5));
  }

  @Test
  void relative_walls_are_measured_along_the_exact_facing() {
    Arena room = Arena.rectangle(4, 4);
    ExploredMap map = new ExploredMap(room, Optional.empty());
    room.floorTiles().forEach(map::reveal);

    List<WallReading> walls =
        map.surroundingsOf(new Position(0.5, 0.5), new Angle(45), DirectionStyle.RELATIVE).walls();

    assertThat(walls.get(0).direction()).isEqualTo(new Angle(45));
    assertThat(walls.get(0).distance()).contains(new Distance(5));
    assertThat(walls.get(1).direction()).isEqualTo(new Angle(135));
  }

  @Test
  void a_fully_revealed_room_tells_its_size() {
    Arena room = Arena.rectangle(3, 4);
    ExploredMap map = new ExploredMap(room, Optional.empty());
    room.floorTiles().forEach(map::reveal);

    Place place = map.surroundingsOf(new Position(1.5, 1.5), NORTH, DirectionStyle.COMPASS).place();

    assertThat(place).isEqualTo(new Place.Room(Optional.of(new RoomSize(3, 4)), List.of()));
  }

  @Test
  void a_partly_revealed_room_names_its_revealed_passages_but_not_its_size() {
    Arena arena = Arena.drawn(List.of(" 0", " 0", "000", "000", "0000"));
    ExploredMap map = new ExploredMap(arena, Optional.empty());
    map.reveal(new Tile(0, 0));
    map.reveal(new Tile(1, 2));

    Place place = map.surroundingsOf(new Position(1.5, 1.5), NORTH, DirectionStyle.COMPASS).place();

    assertThat(place).isEqualTo(new Place.Room(Optional.empty(), List.of(NORTH)));
  }

  @Test
  void a_corridor_continues_towards_its_revealed_floor_neighbors() {
    ExploredMap map = revealedAround(SHORT_CORRIDOR, new Tile(0, 1));

    Place place = map.surroundingsOf(new Position(0.5, 1.5), EAST, DirectionStyle.COMPASS).place();

    assertThat(place).isEqualTo(new Place.Passage(List.of(NORTH, SOUTH)));
  }

  @Test
  void a_revealed_exit_gives_its_bearing_and_whole_meters() {
    ExploredMap map = new ExploredMap(Arena.drawn(List.of("0000")), Optional.of(new Tile(3, 0)));
    map.reveal(new Tile(0, 0));
    Position player = new Position(0.5, 0.5);

    assertThat(map.surroundingsOf(player, NORTH, DirectionStyle.COMPASS).exit()).isEmpty();

    map.reveal(new Tile(2, 0));
    TargetReading exit =
        map.surroundingsOf(player, NORTH, DirectionStyle.COMPASS).exit().orElseThrow();
    assertThat(exit.bearing().degrees()).isCloseTo(90, within(1e-9));
    assertThat(exit.distance()).isEqualTo(new Distance(3));
  }

  private static ExploredMap revealedAround(Arena arena, Tile standingOn) {
    ExploredMap map = new ExploredMap(arena, Optional.empty());
    map.reveal(standingOn);
    return map;
  }

  @Test
  void the_goal_is_measured_to_its_nearest_revealed_tile() {
    ExploredMap map = new ExploredMap(Arena.drawn(List.of("000000")), Optional.empty());
    Position player = new Position(0.5, 0.5);
    Set<Tile> goal = Set.of(new Tile(3, 0), new Tile(4, 0));
    map.reveal(new Tile(0, 0));

    assertThat(map.surroundingsOf(player, NORTH, DirectionStyle.COMPASS, goal).goal()).isEmpty();

    map.reveal(new Tile(4, 0));
    TargetReading nearest =
        map.surroundingsOf(player, NORTH, DirectionStyle.COMPASS, goal).goal().orElseThrow();
    assertThat(nearest.bearing().degrees()).isCloseTo(90, within(1e-9));
    assertThat(nearest.distance()).isEqualTo(new Distance(3));
    assertThat(map.surroundingsOf(player, NORTH, DirectionStyle.COMPASS).goal()).isEmpty();
  }
}
