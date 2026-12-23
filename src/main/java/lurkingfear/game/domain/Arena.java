package lurkingfear.game.domain;

public record Arena(int columns, int rows) {

  private static final double TILE_METERS = 1;
  private static final double TO_TILE_CENTER = 0.5;

  public Arena {
    if (columns < 1 || rows < 1) {
      throw new IllegalArgumentException("an arena needs at least one tile");
    }
  }

  public static Arena tutorial() {
    return new Arena(3, 3);
  }

  public boolean contains(Tile tile) {
    return tile.column() < columns && tile.row() < rows;
  }

  public Tile bottomMiddle() {
    return new Tile(columns / 2, 0);
  }

  public Tile topMiddle() {
    return new Tile(columns / 2, rows - 1);
  }

  public Distance span() {
    return new Distance(Math.hypot(columns * TILE_METERS, rows * TILE_METERS));
  }

  public Position centerOf(Tile tile) {
    if (!contains(tile)) {
      throw new IllegalArgumentException("tile lies outside the arena");
    }
    return new Position(
        (tile.column() + TO_TILE_CENTER) * TILE_METERS,
        (tile.row() + TO_TILE_CENTER) * TILE_METERS);
  }
}
