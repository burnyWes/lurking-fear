package lurkingfear.game.domain;

public record Milliseconds(long value) {

  public Milliseconds {
    if (value < 0) {
      throw new IllegalArgumentException("milliseconds must not be negative");
    }
  }

  public boolean isAtMost(Milliseconds limit) {
    return value <= limit.value;
  }
}
