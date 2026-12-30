package lurkingfear.game.domain;

public record Angle(double degrees) {

  private static final double FULL_TURN = 360;
  private static final double HALF_TURN = 180;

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

  public Angle plus(Angle other) {
    return new Angle(degrees + other.degrees);
  }

  public Angle opposite() {
    return new Angle(degrees + HALF_TURN);
  }

  public Angle reducedBy(double degreesLess) {
    double reducedMagnitude = Math.max(0, magnitude() - degreesLess);
    return new Angle(Math.copySign(reducedMagnitude, degrees));
  }

  public double magnitude() {
    return Math.abs(degrees);
  }

  public double radians() {
    return Math.toRadians(degrees);
  }
}
