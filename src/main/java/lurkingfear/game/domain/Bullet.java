package lurkingfear.game.domain;

public record Bullet(
    Position origin,
    Angle aim,
    Moment fired,
    WeaponKind weapon,
    Position wallHit,
    Distance judgedUpTo,
    boolean struck) {

  public Bullet(Position origin, Angle aim, Moment fired, WeaponKind weapon, Position wallHit) {
    this(origin, aim, fired, weapon, wallHit, new Distance(0), false);
  }

  public Distance travelledBy(Moment now) {
    return weapon.muzzleVelocity().over(now.since(fired));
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

  public boolean isDueToJudge(Position target, Moment now) {
    return judgedUpTo.isShorterThan(origin.distanceTo(target))
        && !isAimedPastWall(target)
        && hasReached(target, now);
  }

  public Bullet judged(Position target) {
    return new Bullet(origin, aim, fired, weapon, wallHit, origin.distanceTo(target), struck);
  }

  public Bullet afterStriking(Position target) {
    return new Bullet(origin, aim, fired, weapon, wallHit, origin.distanceTo(target), true);
  }

  public boolean piercesTargets() {
    return weapon.piercesTargets();
  }

  public boolean bringsWallImpact() {
    return !struck;
  }

  public ShotOutcome outcomeAgainst(Position target) {
    Angle aimError = aim.minus(origin.bearingTo(target));
    return weapon.judge(aimError, origin.distanceTo(target));
  }
}
