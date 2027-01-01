package lurkingfear.game.domain;

import java.util.Objects;

public record Obstruction(Barrier barrier, Distance distance) {

  public Obstruction {
    Objects.requireNonNull(barrier);
    Objects.requireNonNull(distance);
  }
}
