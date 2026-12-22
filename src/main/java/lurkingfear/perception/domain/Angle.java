package lurkingfear.perception.domain;

public record Angle(double degrees) {

  private static final double FULL_TURN = 360;
  private static final double HALF_TURN = 180;
  private static final double QUARTER_TURN = 90;

  public Angle {
    degrees = normalized(degrees);
  }

  private static double normalized(double degrees) {
    double withinFullTurn = degrees % FULL_TURN;
    if (withinFullTurn <= -HALF_TURN) {
      return withinFullTurn + FULL_TURN;
    }
    if (withinFullTurn > HALF_TURN) {
      return withinFullTurn - FULL_TURN;
    }
    return withinFullTurn == 0 ? 0 : withinFullTurn;
  }

  public Angle minus(Angle other) {
    return new Angle(degrees - other.degrees);
  }

  public double magnitude() {
    return Math.abs(degrees);
  }

  public Angle mirroredFrontToBack() {
    return new Angle(HALF_TURN - degrees);
  }

  public boolean isInFront() {
    return magnitude() < QUARTER_TURN;
  }

  public double radians() {
    return Math.toRadians(degrees);
  }
}
