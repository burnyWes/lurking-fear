package lurkingfear.game.domain;

public record Orbit(Distance radius, Turn direction, double degreesLeft) {

  private static final double SMALLEST_RADIUS_METERS = 3;
  private static final double LARGEST_RADIUS_METERS = 5;
  private static final double SHORTEST_SWEEP_DEGREES = 100;
  private static final double LONGEST_SWEEP_DEGREES = 400;
  private static final double EVEN_CHANCE = 0.5;

  public Orbit {
    if (degreesLeft < 0) {
      throw new IllegalArgumentException("an orbit cannot have less than nothing left");
    }
  }

  public static Orbit random(Randomness randomness) {
    Distance radius =
        new Distance(between(SMALLEST_RADIUS_METERS, LARGEST_RADIUS_METERS, randomness));
    Turn direction = randomness.fraction() < EVEN_CHANCE ? Turn.LEFT : Turn.RIGHT;
    double sweep = between(SHORTEST_SWEEP_DEGREES, LONGEST_SWEEP_DEGREES, randomness);
    return new Orbit(radius, direction, sweep);
  }

  public Orbit advancedBy(double degrees) {
    return new Orbit(radius, direction, Math.max(0, degreesLeft - degrees));
  }

  public boolean isComplete() {
    return degreesLeft == 0;
  }

  public double turnedBy(double degrees) {
    return direction == Turn.RIGHT ? degrees : -degrees;
  }

  private static double between(double smallest, double largest, Randomness randomness) {
    return smallest + (largest - smallest) * randomness.fraction();
  }
}
