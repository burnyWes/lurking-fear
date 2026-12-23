package lurkingfear.game.domain;

public record ShoveZone(Position player, Angle biter) {

  private static final Distance REACH = new Distance(1.5);
  private static final double HALF_WIDTH_DEGREES = 60;

  public static ShoveZone around(Position player, Position biteSpot) {
    return new ShoveZone(player, player.bearingTo(biteSpot));
  }

  public boolean reaches(Position zombie) {
    return !REACH.isShorterThan(player.distanceTo(zombie))
        && player.bearingTo(zombie).minus(biter).magnitude() <= HALF_WIDTH_DEGREES;
  }
}
