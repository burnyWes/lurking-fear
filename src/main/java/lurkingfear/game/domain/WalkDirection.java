package lurkingfear.game.domain;

public enum WalkDirection {
  FORWARD(1.0, new Milliseconds(500)),
  BACKWARD(0.5, new Milliseconds(750));

  private final double paceFactor;
  private final Milliseconds stepInterval;

  WalkDirection(double paceFactor, Milliseconds stepInterval) {
    this.paceFactor = paceFactor;
    this.stepInterval = stepInterval;
  }

  public Angle heading(Angle aim) {
    return this == FORWARD ? aim : aim.opposite();
  }

  public Speed paceFrom(Speed walkingPace) {
    return walkingPace.scaledBy(paceFactor);
  }

  public Milliseconds stepInterval() {
    return stepInterval;
  }
}
