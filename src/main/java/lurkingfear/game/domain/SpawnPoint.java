package lurkingfear.game.domain;

public sealed interface SpawnPoint {

  Position spotFor(Randomness randomness);

  record FixedSpot(Position spot) implements SpawnPoint {

    @Override
    public Position spotFor(Randomness randomness) {
      return spot;
    }
  }

  record RandomEdge(Arena arena, Position player) implements SpawnPoint {

    private static final double FULL_TURN_DEGREES = 360;

    @Override
    public Position spotFor(Randomness randomness) {
      Angle direction = new Angle(randomness.fraction() * FULL_TURN_DEGREES);
      return arena.edgeSpotFacing(player, direction);
    }
  }
}
