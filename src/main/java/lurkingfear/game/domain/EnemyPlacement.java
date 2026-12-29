package lurkingfear.game.domain;

import java.util.Objects;

public record EnemyPlacement(EnemyKind kind, Position spot) {

  public EnemyPlacement {
    Objects.requireNonNull(kind);
    Objects.requireNonNull(spot);
  }
}
