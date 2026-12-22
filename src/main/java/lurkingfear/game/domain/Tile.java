package lurkingfear.game.domain;

public record Tile(int column, int row) {

  public Tile {
    if (column < 0 || row < 0) {
      throw new IllegalArgumentException("tile coordinates must not be negative");
    }
  }
}
