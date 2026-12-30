package lurkingfear.game.domain;

public record DialNumber(int value) {

  public static final int COUNT = 40;
  public static final DialNumber ZERO = new DialNumber(0);

  private static final double FULL_TURN_DEGREES = 360;

  public DialNumber {
    if (value < 0 || value >= COUNT) {
      throw new IllegalArgumentException("a dial number lies between 0 and " + (COUNT - 1));
    }
  }

  public DialNumber plus(int steps) {
    return new DialNumber(Math.floorMod(value + steps, COUNT));
  }

  public int stepsTo(DialNumber other) {
    int forward = Math.floorMod(other.value - value, COUNT);
    return Math.min(forward, COUNT - forward);
  }

  public Angle mark() {
    return new Angle(value * FULL_TURN_DEGREES / COUNT);
  }
}
