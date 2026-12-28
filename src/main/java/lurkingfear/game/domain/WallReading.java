package lurkingfear.game.domain;

import java.util.Objects;
import java.util.Optional;

public record WallReading(Angle direction, Optional<Distance> distance) {

  public WallReading {
    Objects.requireNonNull(direction);
    Objects.requireNonNull(distance);
  }
}
