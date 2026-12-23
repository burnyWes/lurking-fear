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

  public Position towards(Position target, Distance step) {
    double remaining = distanceTo(target).meters();
    if (step.meters() >= remaining) {
      return target;
    }
    double rightwardShare = (target.rightMeters - rightMeters) / remaining;
    double aheadShare = (target.aheadMeters - aheadMeters) / remaining;
    return new Position(
        rightMeters + rightwardShare * step.meters(), aheadMeters + aheadShare * step.meters());
  }

  public Position awayFrom(Position other, Distance step) {
    double apart = other.distanceTo(this).meters();
    double rightwardShare = (rightMeters - other.rightMeters) / apart;
    double aheadShare = (aheadMeters - other.aheadMeters) / apart;
    return new Position(
        rightMeters + rightwardShare * step.meters(), aheadMeters + aheadShare * step.meters());
  }
}
