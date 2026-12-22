package lurkingfear.game.domain;

public record Position(double rightMeters, double aheadMeters) {

  public Distance distanceTo(Position other) {
    return new Distance(
        Math.hypot(other.rightMeters - rightMeters, other.aheadMeters - aheadMeters));
  }

  public Angle bearingTo(Position other) {
    return new Angle(
        Math.toDegrees(
            Math.atan2(other.rightMeters - rightMeters, other.aheadMeters - aheadMeters)));
  }
}
