package lurkingfear.game.domain;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

public final class MazeGenerator {

  static final int MOST_ATTEMPTS = 50;
  static final int NEAREST_ZOMBIE_STEPS = 5;

  private static final int MOST_TRIES_PER_ROOM = 30;
  private static final int SMALLEST_ROOM_SIDE = 2;
  private static final int LARGEST_ROOM_SIDE = 5;
  private static final int CELL_STEP = 2;
  private static final int EXIT_SHARE = 3;

  private MazeGenerator() {}

  public static GeneratedLevel generate(LevelSize size, int zombies, Randomness randomness) {
    if (zombies < 0) {
      throw new IllegalArgumentException("the number of zombies must not be negative");
    }
    for (int attempt = 0; attempt < MOST_ATTEMPTS; attempt++) {
      Optional<GeneratedLevel> level = attempt(size, zombies, randomness);
      if (level.isPresent()) {
        return level.get();
      }
    }
    throw new IllegalStateException("no level of size " + size + " fits " + zombies + " zombies");
  }

  private static Optional<GeneratedLevel> attempt(
      LevelSize size, int zombieCount, Randomness randomness) {
    int sideLength = size.sideLength();
    Set<Tile> floor = carveMaze(sideLength, randomness);
    Optional<List<Room>> placedRooms = placeRooms(size, randomness);
    if (placedRooms.isEmpty()) {
      return Optional.empty();
    }
    List<Room> rooms = placedRooms.get();
    rooms.forEach(room -> floor.addAll(room.tiles()));
    Arena bare = Arena.withFloor(floor);
    List<Tile> corridors =
        TileGrid.inOrder(
            floor.stream()
                .filter(tile -> rooms.stream().noneMatch(room -> room.contains(tile)))
                .toList());
    Tile start = randomness.oneOf(corridors);
    Map<Tile, Integer> distances = bare.walkingDistancesFrom(start);
    Tile exit = exitAmongTheFarthest(distances, randomness);
    Optional<List<Tile>> zombies =
        zombiesOutOfSight(bare, start, exit, distances, zombieCount, randomness);
    Optional<List<Fixture>> fixtures =
        FixtureLayout.lay(floor, rooms, corridors, sideLength, randomness);
    if (zombies.isEmpty() || fixtures.isEmpty()) {
      return Optional.empty();
    }
    return Optional.of(
        new GeneratedLevel(bare.withFixtures(fixtures.get()), start, exit, zombies.get(), rooms));
  }

  private static Set<Tile> carveMaze(int sideLength, Randomness randomness) {
    Set<Tile> floor = new HashSet<>();
    Deque<Tile> trail = new ArrayDeque<>();
    Tile first = randomness.oneOf(cellsOf(sideLength));
    floor.add(first);
    trail.push(first);
    while (!trail.isEmpty()) {
      Tile cell = trail.peek();
      List<WallFace.Side> openSides = new ArrayList<>();
      for (WallFace.Side side : WallFace.Side.values()) {
        TileGrid.step(cell, side, CELL_STEP, sideLength)
            .filter(beside -> !floor.contains(beside))
            .ifPresent(beside -> openSides.add(side));
      }
      if (openSides.isEmpty()) {
        trail.pop();
        continue;
      }
      WallFace.Side side = randomness.oneOf(openSides);
      Tile next = TileGrid.step(cell, side, CELL_STEP, sideLength).orElseThrow();
      floor.add(TileGrid.step(cell, side, 1, sideLength).orElseThrow());
      floor.add(next);
      trail.push(next);
    }
    return floor;
  }

  private static List<Tile> cellsOf(int sideLength) {
    List<Tile> cells = new ArrayList<>();
    for (int row = 0; row < sideLength; row += CELL_STEP) {
      for (int column = 0; column < sideLength; column += CELL_STEP) {
        cells.add(new Tile(column, row));
      }
    }
    return cells;
  }

  private static Optional<List<Room>> placeRooms(LevelSize size, Randomness randomness) {
    List<Room> rooms = new ArrayList<>();
    for (int placed = 0; placed < size.rooms(); placed++) {
      Optional<Room> room = roomBeside(rooms, size.sideLength(), randomness);
      if (room.isEmpty()) {
        return Optional.empty();
      }
      rooms.add(room.get());
    }
    return Optional.of(rooms);
  }

  private static Optional<Room> roomBeside(
      List<Room> rooms, int sideLength, Randomness randomness) {
    for (int attempt = 0; attempt < MOST_TRIES_PER_ROOM; attempt++) {
      int width = randomness.wholeNumberBetween(SMALLEST_ROOM_SIDE, LARGEST_ROOM_SIDE);
      int height = randomness.wholeNumberBetween(SMALLEST_ROOM_SIDE, LARGEST_ROOM_SIDE);
      Tile corner =
          new Tile(
              randomness.wholeNumberBetween(0, sideLength - width),
              randomness.wholeNumberBetween(0, sideLength - height));
      Room room = new Room(corner, width, height);
      if (rooms.stream().allMatch(room::keepsATileApartFrom)) {
        return Optional.of(room);
      }
    }
    return Optional.empty();
  }

  private static Tile exitAmongTheFarthest(Map<Tile, Integer> distances, Randomness randomness) {
    List<Tile> nearestFirst =
        distances.keySet().stream()
            .sorted(
                Comparator.<Tile>comparingInt(distances::get).thenComparing(TileGrid.ROW_BY_ROW))
            .toList();
    int farthestThird = (nearestFirst.size() + EXIT_SHARE - 1) / EXIT_SHARE;
    return randomness.oneOf(
        nearestFirst.subList(nearestFirst.size() - farthestThird, nearestFirst.size()));
  }

  private static Optional<List<Tile>> zombiesOutOfSight(
      Arena arena,
      Tile start,
      Tile exit,
      Map<Tile, Integer> distances,
      int count,
      Randomness randomness) {
    Position startSpot = arena.centerOf(start);
    List<Tile> candidates =
        new ArrayList<>(
            TileGrid.inOrder(
                distances.keySet().stream()
                    .filter(tile -> distances.get(tile) >= NEAREST_ZOMBIE_STEPS)
                    .filter(tile -> !tile.equals(exit))
                    .filter(tile -> !arena.canSee(startSpot, arena.centerOf(tile)))
                    .toList()));
    if (candidates.size() < count) {
      return Optional.empty();
    }
    List<Tile> zombies = new ArrayList<>();
    for (int placed = 0; placed < count; placed++) {
      zombies.add(TileGrid.takeAny(candidates, randomness));
    }
    return Optional.of(zombies);
  }
}
