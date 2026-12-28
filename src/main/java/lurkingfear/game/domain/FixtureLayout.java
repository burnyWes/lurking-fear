package lurkingfear.game.domain;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;

final class FixtureLayout {

  static final double SPACING_METERS = 4;
  static final int FLOOR_TILES_PER_NEON_TUBE = 20;

  private static final int OUTER_WALL_METERS_PER_WINDOW = 15;
  private static final int FEWEST_DRIPS = 1;
  private static final int MOST_DRIPS = 2;
  private static final int DEAD_END_NEIGHBORS = 1;
  private static final int CROSSING_NEIGHBORS = 3;

  private final Set<Tile> floor;
  private final int sideLength;
  private final Randomness randomness;
  private final List<Fixture> placed = new ArrayList<>();
  private final int mostNeonTubes;
  private int neonTubes;

  private FixtureLayout(Set<Tile> floor, int sideLength, Randomness randomness) {
    this.floor = floor;
    this.sideLength = sideLength;
    this.randomness = randomness;
    this.mostNeonTubes = floor.size() / FLOOR_TILES_PER_NEON_TUBE;
  }

  static Optional<List<Fixture>> lay(
      Set<Tile> floor,
      List<Room> rooms,
      List<Tile> corridors,
      int sideLength,
      Randomness randomness) {
    FixtureLayout layout = new FixtureLayout(floor, sideLength, randomness);
    layout.windows();
    rooms.forEach(room -> layout.neonTubeAbove(room.center()));
    if (!layout.drips(corridors)) {
      return Optional.empty();
    }
    layout.neonTubesAtCrossings(corridors);
    return Optional.of(List.copyOf(layout.placed));
  }

  private void windows() {
    List<Fixture> outerWindows = new ArrayList<>();
    for (Tile tile : TileGrid.inOrder(floor)) {
      for (WallFace.Side side : WallFace.Side.values()) {
        if (TileGrid.step(tile, side, 1, sideLength).isEmpty()) {
          outerWindows.add(Fixture.window(tile, side));
        }
      }
    }
    int wanted =
        Math.max(1, Math.round((float) outerWindows.size() / OUTER_WALL_METERS_PER_WINDOW));
    int windows = 0;
    for (Fixture window : TileGrid.shuffled(outerWindows, randomness)) {
      if (windows < wanted && placeIfSpaced(window)) {
        windows++;
      }
    }
  }

  private void neonTubeAbove(Tile tile) {
    if (neonTubes < mostNeonTubes && placeIfSpaced(Fixture.neonTube(tile))) {
      neonTubes++;
    }
  }

  private boolean drips(List<Tile> corridors) {
    int wanted = randomness.wholeNumberBetween(FEWEST_DRIPS, MOST_DRIPS);
    List<Tile> deadEnds =
        corridors.stream().filter(tile -> neighborsOf(tile) == DEAD_END_NEIGHBORS).toList();
    List<Tile> preferred = new ArrayList<>(TileGrid.shuffled(deadEnds, randomness));
    preferred.addAll(TileGrid.shuffled(corridors, randomness));
    int drips = 0;
    for (Tile tile : preferred) {
      if (drips < wanted && placeIfSpaced(Fixture.drip(tile))) {
        drips++;
      }
    }
    return drips >= FEWEST_DRIPS;
  }

  private void neonTubesAtCrossings(List<Tile> corridors) {
    List<Tile> crossings =
        corridors.stream().filter(tile -> neighborsOf(tile) >= CROSSING_NEIGHBORS).toList();
    TileGrid.shuffled(crossings, randomness).forEach(this::neonTubeAbove);
  }

  private int neighborsOf(Tile tile) {
    return TileGrid.floorNeighborsOf(tile, floor, sideLength);
  }

  private boolean placeIfSpaced(Fixture fixture) {
    boolean spaced =
        placed.stream()
            .allMatch(other -> other.spot().distanceTo(fixture.spot()).meters() >= SPACING_METERS);
    if (spaced) {
      placed.add(fixture);
    }
    return spaced;
  }
}
