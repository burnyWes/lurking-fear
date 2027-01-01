package lurkingfear.game.domain;

import java.util.Objects;

public record Find(FindKind kind, int amount) {

  public Find {
    Objects.requireNonNull(kind);
    if (amount < 1) {
      throw new IllegalArgumentException("a find holds at least one piece");
    }
  }
}
