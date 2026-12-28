package lurkingfear.game.domain;

import java.util.Collection;

public record TileBounds(int leftColumn, int bottomRow, int rightColumn, int topRow) {

  public TileBounds {
    if (rightColumn < leftColumn || topRow < bottomRow) {
      throw new IllegalArgumentException("bounds must enclose at least one tile");
    }
  }

  public static TileBounds around(Collection<Tile> tiles) {
    if (tiles.isEmpty()) {
      throw new IllegalArgumentException("bounds need at least one tile");
    }
    return new TileBounds(
        tiles.stream().mapToInt(Tile::column).min().orElseThrow(),
        tiles.stream().mapToInt(Tile::row).min().orElseThrow(),
        tiles.stream().mapToInt(Tile::column).max().orElseThrow(),
        tiles.stream().mapToInt(Tile::row).max().orElseThrow());
  }

  public Position clamp(Position point) {
    return new Position(
        within(point.rightMeters(), leftColumn, rightColumn + 1),
        within(point.aheadMeters(), bottomRow, topRow + 1));
  }

  private static double within(double meters, double lowest, double highest) {
    return Math.max(lowest, Math.min(highest, meters));
  }
}
