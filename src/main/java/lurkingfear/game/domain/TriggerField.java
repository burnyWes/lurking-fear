package lurkingfear.game.domain;

import java.util.Objects;
import java.util.Optional;
import java.util.Set;

public record TriggerField(
    FieldNumber number,
    Set<Tile> tiles,
    Optional<ChainLink> armedAfter,
    Position entrance,
    Fixture window) {

  public TriggerField {
    Objects.requireNonNull(number);
    Objects.requireNonNull(armedAfter);
    Objects.requireNonNull(entrance);
    Objects.requireNonNull(window);
    tiles = Set.copyOf(tiles);
    if (tiles.isEmpty()) {
      throw new IllegalArgumentException("a trigger field needs at least one tile");
    }
    if (window.kind() != FixtureKind.WINDOW) {
      throw new IllegalArgumentException("the dog breaks in through a window: " + window);
    }
  }

  public boolean covers(Tile tile) {
    return tiles.contains(tile);
  }

  public boolean isArmedBy(Goals goals) {
    return armedAfter.map(goals::hasPassed).orElse(true);
  }
}
