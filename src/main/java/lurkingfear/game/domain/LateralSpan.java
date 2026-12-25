package lurkingfear.game.domain;

public record LateralSpan(double leftMeters, double rightMeters) {

  public LateralSpan {
    if (rightMeters < leftMeters) {
      throw new IllegalArgumentException("a span must not end left of where it starts");
    }
  }

  public static LateralSpan centered(double widthMeters) {
    return around(0, widthMeters);
  }

  public static LateralSpan around(double centerMeters, double widthMeters) {
    double halfWidth = widthMeters / 2;
    return new LateralSpan(centerMeters - halfWidth, centerMeters + halfWidth);
  }

  public boolean covers(Angle aimError, Distance distance, double spreadDegrees) {
    double leftEdge = degreesTowards(leftMeters, distance) - spreadDegrees;
    double rightEdge = degreesTowards(rightMeters, distance) + spreadDegrees;
    return aimError.degrees() >= leftEdge && aimError.degrees() <= rightEdge;
  }

  private static double degreesTowards(double lateralMeters, Distance distance) {
    return Math.toDegrees(Math.atan2(lateralMeters, distance.meters()));
  }
}
