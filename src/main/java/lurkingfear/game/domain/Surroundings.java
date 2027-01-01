package lurkingfear.game.domain;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

public record Surroundings(
    CompassDirection facing,
    List<WallReading> walls,
    Place place,
    Optional<TargetReading> exit,
    Optional<TargetReading> goal) {

  public Surroundings {
    Objects.requireNonNull(facing);
    walls = List.copyOf(walls);
    Objects.requireNonNull(place);
    Objects.requireNonNull(exit);
    Objects.requireNonNull(goal);
  }

  public Surroundings(
      CompassDirection facing, List<WallReading> walls, Place place, Optional<TargetReading> exit) {
    this(facing, walls, place, exit, Optional.empty());
  }
}
