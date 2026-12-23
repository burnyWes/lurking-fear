package lurkingfear.game.domain;

import java.util.ArrayList;
import java.util.List;

public record Bullet(
    Position origin,
    Angle aim,
    Moment fired,
    WeaponKind weapon,
    Position wallHit,
    Distance judgedUpTo,
    List<Zombie> struck) {

  public Bullet {
    struck = List.copyOf(struck);
  }

  public Bullet(Position origin, Angle aim, Moment fired, WeaponKind weapon, Position wallHit) {
    this(origin, aim, fired, weapon, wallHit, new Distance(0), List.of());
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

  public boolean isDueToJudge(Zombie target, Moment now) {
    Position spot = target.position();
    return !struck.contains(target)
        && judgedUpTo.isShorterThan(origin.distanceTo(spot))
        && !isAimedPastWall(spot)
        && hasReached(spot, now);
  }

  public Bullet judged(Position target) {
    return new Bullet(origin, aim, fired, weapon, wallHit, origin.distanceTo(target), struck);
  }

  public Bullet afterStriking(Zombie target) {
    List<Zombie> struckSoFar = new ArrayList<>(struck);
    struckSoFar.add(target);
    return new Bullet(
        origin, aim, fired, weapon, wallHit, origin.distanceTo(target.position()), struckSoFar);
  }

  public boolean piercesTargets() {
    return weapon.piercesTargets();
  }

  public boolean bringsWallImpact() {
    return struck.isEmpty();
  }

  public ShotOutcome outcomeAgainst(Position target) {
    Angle aimError = aim.minus(origin.bearingTo(target));
    return weapon.judge(aimError, origin.distanceTo(target));
  }
}
