package lurkingfear.game.domain;

public record ZombieRevival(
    double chance,
    Milliseconds shortestDelay,
    Milliseconds longestDelay,
    int mostRisings,
    int fewestHitsAfterRising,
    int mostHitsAfterRising) {

  private static final double CHANCE_IN_THE_MAZE = 0.3;
  private static final Milliseconds SHORTEST_DELAY_IN_THE_MAZE = new Milliseconds(10_000);
  private static final Milliseconds LONGEST_DELAY_IN_THE_MAZE = new Milliseconds(120_000);
  private static final int MOST_RISINGS_IN_THE_MAZE = 2;
  private static final int FEWEST_HITS_AFTER_RISING_IN_THE_MAZE = 1;
  private static final int MOST_HITS_AFTER_RISING_IN_THE_MAZE = 4;

  public ZombieRevival {
    if (chance < 0 || chance > 1) {
      throw new IllegalArgumentException("the chance to rise must lie between zero and one");
    }
    if (longestDelay.isShorterThan(shortestDelay)) {
      throw new IllegalArgumentException("the longest delay must not be shorter than the shortest");
    }
    if (mostRisings < 0) {
      throw new IllegalArgumentException("the number of risings must not be negative");
    }
    if (fewestHitsAfterRising < 1) {
      throw new IllegalArgumentException("a risen zombie must take at least one hit");
    }
    if (mostHitsAfterRising < fewestHitsAfterRising) {
      throw new IllegalArgumentException("the most hits must not be fewer than the fewest");
    }
  }

  public static ZombieRevival inTheMaze() {
    return new ZombieRevival(
        CHANCE_IN_THE_MAZE,
        SHORTEST_DELAY_IN_THE_MAZE,
        LONGEST_DELAY_IN_THE_MAZE,
        MOST_RISINGS_IN_THE_MAZE,
        FEWEST_HITS_AFTER_RISING_IN_THE_MAZE,
        MOST_HITS_AFTER_RISING_IN_THE_MAZE);
  }

  public boolean allowsRisingAfter(int risingsSoFar, ShotOutcome fatalShot, Randomness randomness) {
    if (fatalShot == ShotOutcome.CRITICAL || risingsSoFar >= mostRisings) {
      return false;
    }
    return randomness.fraction() < chance;
  }

  public Milliseconds delay(Randomness randomness) {
    return randomness.durationBetween(shortestDelay, longestDelay);
  }

  public int lifePointsAfterRising(Randomness randomness) {
    return randomness.wholeNumberBetween(fewestHitsAfterRising, mostHitsAfterRising);
  }
}
