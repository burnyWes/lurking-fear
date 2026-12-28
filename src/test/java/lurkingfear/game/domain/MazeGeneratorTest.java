package lurkingfear.game.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;
import java.util.Map;
import java.util.stream.LongStream;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class MazeGeneratorTest {

  private static final int SEEDS = 200;
  private static final int MOST_WALL_FACES_OF_A_LARGE_LEVEL = 300;

  @ParameterizedTest
  @EnumSource(LevelSize.class)
  void the_arena_fills_its_square_and_every_floor_tile_is_reachable(LevelSize size) {
    for (GeneratedLevel level : levelsOf(size, 3)) {
      Arena arena = level.arena();
      int side = size.sideLength();

      assertThat(arena.floorTiles())
          .allMatch(tile -> tile.column() < side && tile.row() < side)
          .anyMatch(tile -> tile.column() == side - 1)
          .anyMatch(tile -> tile.row() == side - 1);
      assertThat(arena.walkingDistancesFrom(level.start())).hasSameSizeAs(arena.floorTiles());
    }
  }

  @ParameterizedTest
  @EnumSource(LevelSize.class)
  void the_exit_lies_among_the_third_of_tiles_farthest_from_the_start(LevelSize size) {
    for (GeneratedLevel level : levelsOf(size, 3)) {
      Map<Tile, Integer> distances = level.arena().walkingDistancesFrom(level.start());
      int exitDistance = distances.get(level.exit());
      long farther = distances.values().stream().filter(steps -> steps > exitDistance).count();

      assertThat(farther).isLessThan((distances.size() + 2) / 3);
    }
  }

  @ParameterizedTest
  @EnumSource(LevelSize.class)
  void zombies_lie_apart_out_of_sight_and_at_least_five_steps_from_the_start(LevelSize size) {
    for (GeneratedLevel level : levelsOf(size, size.mostZombies())) {
      Arena arena = level.arena();
      Map<Tile, Integer> distances = arena.walkingDistancesFrom(level.start());
      Position start = arena.centerOf(level.start());

      assertThat(level.zombies()).hasSize(size.mostZombies()).doesNotHaveDuplicates();
      assertThat(level.zombies()).doesNotContain(level.start(), level.exit());
      assertThat(level.zombies())
          .allMatch(zombie -> distances.get(zombie) >= MazeGenerator.NEAREST_ZOMBIE_STEPS)
          .noneMatch(zombie -> arena.canSee(start, arena.centerOf(zombie)));
    }
  }

  @Test
  void a_level_without_zombies_has_none() {
    assertThat(MazeGenerator.generate(LevelSize.SMALL, 0, new SeededRandomness(1)).zombies())
        .isEmpty();
  }

  @Test
  void gives_up_when_the_zombies_cannot_be_placed() {
    assertThatThrownBy(() -> MazeGenerator.generate(LevelSize.SMALL, 500, new SeededRandomness(1)))
        .isInstanceOf(IllegalStateException.class);
  }

  @Test
  void the_same_seed_brings_the_same_level() {
    assertThat(MazeGenerator.generate(LevelSize.MEDIUM, 3, new SeededRandomness(7)))
        .isEqualTo(MazeGenerator.generate(LevelSize.MEDIUM, 3, new SeededRandomness(7)));
  }

  @ParameterizedTest
  @EnumSource(LevelSize.class)
  void rooms_of_two_to_five_tiles_a_side_keep_apart_and_lie_on_the_floor(LevelSize size) {
    for (GeneratedLevel level : levelsOf(size, 3)) {
      List<Room> rooms = level.rooms();

      assertThat(rooms).hasSize(size.rooms());
      assertThat(rooms)
          .allMatch(room -> room.width() >= 2 && room.width() <= 5)
          .allMatch(room -> room.height() >= 2 && room.height() <= 5)
          .allMatch(room -> level.arena().floorTiles().containsAll(room.tiles()));
      for (Room room : rooms) {
        assertThat(rooms.stream().filter(other -> other != room))
            .allMatch(room::keepsATileApartFrom);
      }
    }
  }

  @ParameterizedTest
  @EnumSource(LevelSize.class)
  void the_start_lies_in_a_corridor(LevelSize size) {
    for (GeneratedLevel level : levelsOf(size, 3)) {
      assertThat(level.rooms()).noneMatch(room -> room.contains(level.start()));
    }
  }

  @ParameterizedTest
  @EnumSource(LevelSize.class)
  void the_rooms_close_loops_in_the_maze(LevelSize size) {
    for (GeneratedLevel level : levelsOf(size, 3)) {
      var floor = level.arena().floorTiles();
      long neighborPairs =
          floor.stream()
              .flatMap(tile ->
                  Stream.of(
                      new Tile(tile.column() + 1, tile.row()),
                      new Tile(tile.column(), tile.row() + 1)))
              .filter(floor::contains)
              .count();

      assertThat(neighborPairs).isGreaterThan(floor.size() - 1);
    }
  }

  @Test
  void large_levels_keep_their_wall_faces_few_enough_for_the_wall_hums() {
    int most =
        levelsOf(LevelSize.LARGE, 3).stream()
            .mapToInt(level -> level.arena().wallFaceCount())
            .max()
            .orElseThrow();

    assertThat(most).isLessThanOrEqualTo(MOST_WALL_FACES_OF_A_LARGE_LEVEL);
  }

  @ParameterizedTest
  @EnumSource(LevelSize.class)
  void windows_sit_in_the_outer_walls(LevelSize size) {
    int side = size.sideLength();
    for (GeneratedLevel level : levelsOf(size, 3)) {
      List<Position> windows = spotsOf(level, FixtureKind.WINDOW);

      assertThat(windows)
          .isNotEmpty()
          .allMatch(spot ->
              spot.rightMeters() == 0
                  || spot.rightMeters() == side
                  || spot.aheadMeters() == 0
                  || spot.aheadMeters() == side);
    }
  }

  @ParameterizedTest
  @EnumSource(LevelSize.class)
  void one_or_two_drips_and_at_most_one_neon_tube_per_twenty_floor_tiles(LevelSize size) {
    for (GeneratedLevel level : levelsOf(size, 3)) {
      int floorTiles = level.arena().floorTiles().size();

      assertThat(spotsOf(level, FixtureKind.DRIP)).hasSizeBetween(1, 2);
      assertThat(spotsOf(level, FixtureKind.NEON_TUBE))
          .hasSizeLessThanOrEqualTo(floorTiles / FixtureLayout.FLOOR_TILES_PER_NEON_TUBE);
    }
  }

  @ParameterizedTest
  @EnumSource(LevelSize.class)
  void room_sounds_keep_four_meters_apart(LevelSize size) {
    for (GeneratedLevel level : levelsOf(size, 3)) {
      List<Fixture> fixtures = level.arena().fixtures();
      for (Fixture fixture : fixtures) {
        assertThat(fixtures.stream().filter(other -> other != fixture))
            .allMatch(other ->
                other.spot().distanceTo(fixture.spot()).meters() >= FixtureLayout.SPACING_METERS);
      }
    }
  }

  @ParameterizedTest
  @EnumSource(LevelSize.class)
  void most_rooms_get_a_neon_tube_above_their_middle(LevelSize size) {
    long roomsWithTube = 0;
    long rooms = 0;
    for (GeneratedLevel level : levelsOf(size, 3)) {
      List<Position> tubes = spotsOf(level, FixtureKind.NEON_TUBE);
      for (Room room : level.rooms()) {
        rooms++;
        if (tubes.contains(level.arena().centerOf(room.center()))) {
          roomsWithTube++;
        }
      }
    }

    assertThat(roomsWithTube).isGreaterThan(rooms / 2);
  }

  private static List<Position> spotsOf(GeneratedLevel level, FixtureKind kind) {
    return level.arena().fixtures().stream()
        .filter(fixture -> fixture.kind() == kind)
        .map(Fixture::spot)
        .toList();
  }

  private static List<GeneratedLevel> levelsOf(LevelSize size, int zombies) {
    return LongStream.range(0, SEEDS)
        .mapToObj(seed -> MazeGenerator.generate(size, zombies, new SeededRandomness(seed)))
        .toList();
  }
}
