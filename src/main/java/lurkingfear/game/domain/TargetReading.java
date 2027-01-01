package lurkingfear.game.domain;

import java.util.Objects;

public record TargetReading(Angle bearing, Distance distance) {

  public TargetReading {
    Objects.requireNonNull(bearing);
    Objects.requireNonNull(distance);
  }
}
