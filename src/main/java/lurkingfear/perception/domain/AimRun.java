package lurkingfear.perception.domain;

import java.util.ArrayList;
import java.util.List;

public final class AimRun {

  private final Angle target;
  private final int plannedShots;
  private final List<Angle> deviations = new ArrayList<>();

  public AimRun(Angle target, int plannedShots) {
    if (plannedShots < 1) {
      throw new IllegalArgumentException("an aim run needs at least one shot");
    }
    this.target = target;
    this.plannedShots = plannedShots;
  }

  public Angle target() {
    return target;
  }

  public Angle shoot(Angle facing) {
    if (isFinished()) {
      throw new IllegalStateException("all shots have been fired");
    }
    Angle deviation = facing.minus(target);
    deviations.add(deviation);
    return deviation;
  }

  public int remainingShots() {
    return plannedShots - deviations.size();
  }

  public boolean isFinished() {
    return remainingShots() == 0;
  }

  public AimSpread spread() {
    return new AimSpread(deviations);
  }
}
