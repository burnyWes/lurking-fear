package lurkingfear.game.domain;

public record Bullet(
    Position origin, Angle aim, Moment fired, Speed speed, Position wallHit, boolean pastTarget) {

  public Bullet(Position origin, Angle aim, Moment fired, Speed speed, Position wallHit) {
    this(origin, aim, fired, speed, wallHit, false);
  }

  public Distance travelledBy(Moment now) {
    return speed.over(now.since(fired));
  }

  public boolean hasReached(Position target, Moment now) {
    return travelledBy(now).meters() >= origin.distanceTo(target).meters();
  }

  public boolean hasReachedWall(Moment now) {
    return hasReached(wallHit, now);
  }

  public boolean isAimedPastWall(Position target) {
    return origin.distanceTo(wallHit).meters() < origin.distanceTo(target).meters();
  }

  public boolean hasArrivedAt(Position target, Moment now) {
    return !pastTarget && !isAimedPastWall(target) && hasReached(target, now);
  }

  public Bullet passedTarget() {
    return new Bullet(origin, aim, fired, speed, wallHit, true);
  }

  public ShotOutcome outcomeAgainst(Position target) {
    Angle aimError = aim.minus(origin.bearingTo(target));
    return ShotOutcome.judge(aimError, origin.distanceTo(target));
  }
}
