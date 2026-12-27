package lurkingfear.game.domain;

public record Tile(int column, int row) {

  public Tile {
    if (column < 0 || row < 0) {
      throw new IllegalArgumentException("tile coordinates must not be negative");
    }
  }

  public boolean covers(Position position) {
    return Math.floor(position.rightMeters()) == column
        && Math.floor(position.aheadMeters()) == row;
  }
}
