package lurkingfear.game.domain;

import java.util.OptionalDouble;

public record Orbit(
    Distance radius, Turn direction, double degreesLeft, OptionalDouble degreesBeforeTurnaround) {

  private static final double SMALLEST_RADIUS_METERS = 3;
  private static final double LARGEST_RADIUS_METERS = 5;
  private static final double SHORTEST_SWEEP_DEGREES = 100;
  private static final double LONGEST_SWEEP_DEGREES = 400;
  private static final double LATEST_TURNAROUND_DEGREES = 100;
  private static final double EVEN_CHANCE = 0.5;
  private static final double TURNAROUND_CHANCE = 0.25;

  public Orbit {
    if (degreesLeft < 0) {
      throw new IllegalArgumentException("an orbit cannot have less than nothing left");
    }
    if (degreesBeforeTurnaround.isPresent() && degreesBeforeTurnaround.getAsDouble() < 0) {
      throw new IllegalArgumentException("a turnaround cannot lie behind the dog");
    }
  }

  public static Orbit random(Randomness randomness) {
    Distance radius =
        new Distance(between(SMALLEST_RADIUS_METERS, LARGEST_RADIUS_METERS, randomness));
    Turn direction = randomness.fraction() < EVEN_CHANCE ? Turn.LEFT : Turn.RIGHT;
    double sweep = between(SHORTEST_SWEEP_DEGREES, LONGEST_SWEEP_DEGREES, randomness);
    return new Orbit(radius, direction, sweep, randomTurnaround(randomness));
  }

  public Orbit advancedBy(double degrees) {
    if (degreesBeforeTurnaround.isPresent()) {
      double beforeTurnaround = Math.max(0, degreesBeforeTurnaround.getAsDouble() - degrees);
      return new Orbit(radius, direction, degreesLeft, OptionalDouble.of(beforeTurnaround));
    }
    return new Orbit(
        radius, direction, Math.max(0, degreesLeft - degrees), degreesBeforeTurnaround);
  }

  public double degreesUntilNextStop() {
    return degreesBeforeTurnaround.orElse(degreesLeft);
  }

  public boolean isTurnaroundDue() {
    return degreesBeforeTurnaround.isPresent() && degreesBeforeTurnaround.getAsDouble() == 0;
  }

  public Orbit turnedAround() {
    return new Orbit(radius, opposite(), degreesLeft, OptionalDouble.empty());
  }

  public Orbit reversed() {
    return new Orbit(radius, opposite(), degreesLeft, degreesBeforeTurnaround);
  }

  public boolean isComplete() {
    return degreesBeforeTurnaround.isEmpty() && degreesLeft == 0;
  }

  public double turnedBy(double degrees) {
    return direction == Turn.RIGHT ? degrees : -degrees;
  }

  private Turn opposite() {
    return direction == Turn.LEFT ? Turn.RIGHT : Turn.LEFT;
  }

  private static OptionalDouble randomTurnaround(Randomness randomness) {
    boolean turnsAround = randomness.fraction() >= 1 - TURNAROUND_CHANCE;
    if (!turnsAround) {
      return OptionalDouble.empty();
    }
    return OptionalDouble.of(LATEST_TURNAROUND_DEGREES * randomness.fraction());
  }

  private static double between(double smallest, double largest, Randomness randomness) {
    return smallest + (largest - smallest) * randomness.fraction();
  }
}
