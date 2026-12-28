package lurkingfear.game.domain;

import java.util.Objects;

public record ExitReading(Angle bearing, Distance distance) {

  public ExitReading {
    Objects.requireNonNull(bearing);
    Objects.requireNonNull(distance);
  }
}
