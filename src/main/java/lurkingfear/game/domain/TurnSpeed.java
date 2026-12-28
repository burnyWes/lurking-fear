package lurkingfear.game.domain;

public record TurnSpeed(int degreesPerSecond) {

  private static final int SLOWEST = 45;
  private static final int FASTEST = 180;
  private static final int STEP = 15;
  private static final int STANDARD = 90;
  private static final int FAST_FACTOR = 3;
  private static final double MILLIS_PER_SECOND = 1000;

  public TurnSpeed {
    if (degreesPerSecond < SLOWEST || degreesPerSecond > FASTEST) {
      throw new IllegalArgumentException("a turn speed lies between 45 and 180 degrees per second");
    }
    if (degreesPerSecond % STEP != 0) {
      throw new IllegalArgumentException("a turn speed moves in steps of 15 degrees per second");
    }
  }

  public static TurnSpeed standard() {
    return new TurnSpeed(STANDARD);
  }

  public TurnSpeed faster() {
    return degreesPerSecond == FASTEST ? this : new TurnSpeed(degreesPerSecond + STEP);
  }

  public TurnSpeed slower() {
    return degreesPerSecond == SLOWEST ? this : new TurnSpeed(degreesPerSecond - STEP);
  }

  public int fastDegreesPerSecond() {
    return degreesPerSecond * FAST_FACTOR;
  }

  public Angle angleAfter(Milliseconds elapsed, boolean fast) {
    int speed = fast ? fastDegreesPerSecond() : degreesPerSecond;
    return new Angle(speed * elapsed.value() / MILLIS_PER_SECOND);
  }
}
