package lurkingfear.game.domain;

public record Speed(double metersPerSecond) {

  private static final double MILLIS_PER_SECOND = 1000;

  public Speed {
    if (metersPerSecond < 0) {
      throw new IllegalArgumentException("speed must not be negative");
    }
  }

  public boolean isStationary() {
    return metersPerSecond == 0;
  }

  public Speed scaledBy(double factor) {
    return new Speed(metersPerSecond * factor);
  }

  public Distance over(Milliseconds duration) {
    return new Distance(metersPerSecond * duration.value() / MILLIS_PER_SECOND);
  }
}
