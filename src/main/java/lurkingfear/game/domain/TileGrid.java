package lurkingfear.game.domain;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.Set;

final class TileGrid {

  static final Comparator<Tile> ROW_BY_ROW =
      Comparator.comparingInt(Tile::row).thenComparingInt(Tile::column);

  private TileGrid() {}

  static List<Tile> inOrder(Collection<Tile> tiles) {
    return tiles.stream().sorted(ROW_BY_ROW).toList();
  }

  static Optional<Tile> step(Tile from, WallFace.Side side, int tiles, int sideLength) {
    int column = from.column() + side.rightward() * tiles;
    int row = from.row() + side.ahead() * tiles;
    if (column < 0 || row < 0 || column >= sideLength || row >= sideLength) {
      return Optional.empty();
    }
    return Optional.of(new Tile(column, row));
  }

  static int floorNeighborsOf(Tile tile, Set<Tile> floor, int sideLength) {
    int neighbors = 0;
    for (WallFace.Side side : WallFace.Side.values()) {
      if (step(tile, side, 1, sideLength).filter(floor::contains).isPresent()) {
        neighbors++;
      }
    }
    return neighbors;
  }

  static <T> T takeAny(List<T> remaining, Randomness randomness) {
    return remaining.remove(randomness.wholeNumberBetween(0, remaining.size() - 1));
  }

  static <T> List<T> shuffled(Collection<T> items, Randomness randomness) {
    List<T> remaining = new ArrayList<>(items);
    List<T> shuffled = new ArrayList<>();
    while (!remaining.isEmpty()) {
      shuffled.add(takeAny(remaining, randomness));
    }
    return shuffled;
  }
}
