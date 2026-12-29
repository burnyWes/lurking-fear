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

  public Position ahead(Angle direction, Distance step) {
    return new Position(
        rightMeters + Math.sin(direction.radians()) * step.meters(),
        aheadMeters + Math.cos(direction.radians()) * step.meters());
  }

  public Position aroundBy(Position center, double degrees) {
    Angle turned = new Angle(center.bearingTo(this).degrees() + degrees);
    return center.ahead(turned, center.distanceTo(this));
  }

  public Position awayFrom(Position other, Distance step) {
    double apart = other.distanceTo(this).meters();
    double rightwardShare = (rightMeters - other.rightMeters) / apart;
    double aheadShare = (aheadMeters - other.aheadMeters) / apart;
    return new Position(
        rightMeters + rightwardShare * step.meters(), aheadMeters + aheadShare * step.meters());
  }

  public Position nearestPointOn(Position start, Position end) {
    double rightward = end.rightMeters - start.rightMeters;
    double ahead = end.aheadMeters - start.aheadMeters;
    double squaredLength = rightward * rightward + ahead * ahead;
    if (squaredLength == 0) {
      return start;
    }
    double alongShare =
        ((rightMeters - start.rightMeters) * rightward + (aheadMeters - start.aheadMeters) * ahead)
            / squaredLength;
    double clampedShare = Math.max(0, Math.min(1, alongShare));
    return new Position(
        start.rightMeters + clampedShare * rightward, start.aheadMeters + clampedShare * ahead);
  }

  public Distance distanceToSegment(Position start, Position end) {
    return distanceTo(nearestPointOn(start, end));
  }
}
