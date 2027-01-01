package lurkingfear.game.domain;

import java.util.Objects;
import java.util.Set;

public record HintField(FieldNumber number, Set<Tile> tiles) {

  public HintField {
    Objects.requireNonNull(number);
    tiles = Set.copyOf(tiles);
    if (tiles.isEmpty()) {
      throw new IllegalArgumentException("a hint field needs at least one tile");
    }
  }

  public boolean covers(Tile tile) {
    return tiles.contains(tile);
  }
}
