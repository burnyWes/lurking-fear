package lurkingfear.game.domain;

public record BiteShield(Angle direction, Moment until) {

  private static final Milliseconds DURATION = new Milliseconds(1000);
  private static final double HALF_WIDTH_DEGREES = 45;

  public static BiteShield raisedAgainst(Angle direction, Moment now) {
    return new BiteShield(direction, now.plus(DURATION));
  }

  public boolean covers(Angle bearing, Moment now) {
    return !hasLapsedBy(now) && bearing.minus(direction).magnitude() <= HALF_WIDTH_DEGREES;
  }

  public boolean hasLapsedBy(Moment now) {
    return now.hasReached(until);
  }
}
