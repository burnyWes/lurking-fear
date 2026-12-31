package lurkingfear.game.domain;

public record ScreenBearing(Angle offset) {

  private static final double SIDE_DEGREES = 90;
  private static final double FADED_DEGREES = 110;
  private static final double MIDDLE = 0.5;

  public static ScreenBearing of(Position from, Position target, Heading heading) {
    return new ScreenBearing(from.bearingTo(target).minus(heading.direction()));
  }

  public double share() {
    return shareAt(offset.degrees());
  }

  static double shareAt(double offsetDegrees) {
    double sideShare = clamped(offsetDegrees / SIDE_DEGREES, -1);
    return MIDDLE + MIDDLE * sideShare;
  }

  public double visibility() {
    double beyondSide = offset.magnitude() - SIDE_DEGREES;
    return 1 - clamped(beyondSide / (FADED_DEGREES - SIDE_DEGREES), 0);
  }

  private static double clamped(double value, double lowest) {
    return Math.max(lowest, Math.min(1, value));
  }
}
