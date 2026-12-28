package lurkingfear.game.domain;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public record Room(Tile corner, int width, int height) {

  public Room {
    Objects.requireNonNull(corner);
    if (width < 1 || height < 1) {
      throw new IllegalArgumentException("a room needs at least one tile");
    }
  }

  public boolean contains(Tile tile) {
    return tile.column() >= corner.column()
        && tile.column() < corner.column() + width
        && tile.row() >= corner.row()
        && tile.row() < corner.row() + height;
  }

  public Tile center() {
    return new Tile(corner.column() + (width - 1) / 2, corner.row() + (height - 1) / 2);
  }

  public List<Tile> tiles() {
    List<Tile> tiles = new ArrayList<>();
    for (int column = corner.column(); column < corner.column() + width; column++) {
      for (int row = corner.row(); row < corner.row() + height; row++) {
        tiles.add(new Tile(column, row));
      }
    }
    return List.copyOf(tiles);
  }

  public boolean keepsATileApartFrom(Room other) {
    return corner.column() + width < other.corner.column()
        || other.corner.column() + other.width < corner.column()
        || corner.row() + height < other.corner.row()
        || other.corner.row() + other.height < corner.row();
  }
}
