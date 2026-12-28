package lurkingfear.game.domain;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

public record Surroundings(
    CompassDirection facing, List<WallReading> walls, Place place, Optional<ExitReading> exit) {

  public Surroundings {
    Objects.requireNonNull(facing);
    walls = List.copyOf(walls);
    Objects.requireNonNull(place);
    Objects.requireNonNull(exit);
  }
}
