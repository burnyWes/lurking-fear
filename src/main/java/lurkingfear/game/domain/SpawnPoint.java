package lurkingfear.game.domain;

import java.util.List;

public sealed interface SpawnPoint {

  Position spotFor(int spawnedSoFar, Randomness randomness);

  record FixedSpot(Position spot) implements SpawnPoint {

    @Override
    public Position spotFor(int spawnedSoFar, Randomness randomness) {
      return spot;
    }
  }

  record RandomEdge(Arena arena, Position player) implements SpawnPoint {

    private static final double FULL_TURN_DEGREES = 360;

    @Override
    public Position spotFor(int spawnedSoFar, Randomness randomness) {
      Angle direction = new Angle(randomness.fraction() * FULL_TURN_DEGREES);
      return arena.edgeSpotFacing(player, direction);
    }
  }

  record InSequence(List<Position> spots) implements SpawnPoint {

    public InSequence {
      if (spots.isEmpty()) {
        throw new IllegalArgumentException("a sequence needs at least one spot");
      }
      spots = List.copyOf(spots);
    }

    @Override
    public Position spotFor(int spawnedSoFar, Randomness randomness) {
      int lastSpot = spots.size() - 1;
      return spots.get(Math.min(spawnedSoFar, lastSpot));
    }
  }
}
