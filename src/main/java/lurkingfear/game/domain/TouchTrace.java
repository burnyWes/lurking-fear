package lurkingfear.game.domain;

public record TouchTrace(TouchSample start, TouchSample end) {

  public TouchTrace {
    if (end.timeMillis() < start.timeMillis()) {
      throw new IllegalArgumentException("touch must not end before it starts");
    }
  }

  public double rightwardTravel() {
    return end.x() - start.x();
  }

  public double downwardTravel() {
    return end.y() - start.y();
  }

  public ScreenDistance travel() {
    return new ScreenDistance(Math.hypot(rightwardTravel(), downwardTravel()));
  }

  public Milliseconds duration() {
    return new Milliseconds(end.timeMillis() - start.timeMillis());
  }
}
