package lurkingfear.game.domain;

public record Milliseconds(long value) {

  public Milliseconds {
    if (value < 0) {
      throw new IllegalArgumentException("milliseconds must not be negative");
    }
  }

  public Milliseconds plus(Milliseconds other) {
    return new Milliseconds(value + other.value);
  }

  public Milliseconds minus(Milliseconds other) {
    return new Milliseconds(value - other.value);
  }

  public double seconds() {
    return value / 1000.0;
  }

  public boolean isAtMost(Milliseconds limit) {
    return value <= limit.value;
  }

  public boolean isShorterThan(Milliseconds other) {
    return value < other.value;
  }
}
