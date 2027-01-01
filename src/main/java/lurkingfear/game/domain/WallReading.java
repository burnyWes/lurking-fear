package lurkingfear.game.domain;

import java.util.Objects;
import java.util.Optional;

public record WallReading(Angle direction, Optional<Obstruction> obstruction) {

  public WallReading {
    Objects.requireNonNull(direction);
    Objects.requireNonNull(obstruction);
  }

  public Optional<Distance> distance() {
    return obstruction.map(Obstruction::distance);
  }
}
