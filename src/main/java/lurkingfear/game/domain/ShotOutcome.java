package lurkingfear.game.domain;

public enum ShotOutcome {
  MISS,
  HIT,
  CRITICAL;

  private static final double HEAD_WIDTH_METERS = 0.14;
  private static final double BODY_WIDTH_METERS = 0.6;

  public static ShotOutcome judge(Angle aimError, Distance distance) {
    if (aimError.magnitude() <= halfAngleCovered(HEAD_WIDTH_METERS, distance)) {
      return CRITICAL;
    }
    if (aimError.magnitude() <= halfAngleCovered(BODY_WIDTH_METERS, distance)) {
      return HIT;
    }
    return MISS;
  }

  public boolean isHit() {
    return this != MISS;
  }

  private static double halfAngleCovered(double widthMeters, Distance distance) {
    return Math.toDegrees(Math.atan2(widthMeters / 2, distance.meters()));
  }
}
