package lurkingfear.game.domain;

public record Bullet(Position origin, Angle aim, Moment fired, Speed speed) {

  public Distance travelledBy(Moment now) {
    return speed.over(now.since(fired));
  }

  public boolean hasReached(Position target, Moment now) {
    return travelledBy(now).meters() >= origin.distanceTo(target).meters();
  }

  public boolean hasFlownBeyond(Distance span, Moment now) {
    return travelledBy(now).meters() > span.meters();
  }

  public ShotOutcome outcomeAgainst(Position target) {
    Angle aimError = aim.minus(origin.bearingTo(target));
    return ShotOutcome.judge(aimError, origin.distanceTo(target));
  }
}
