package lurkingfear.game.domain;

public record Moment(long millis) {

  public Moment plus(Milliseconds duration) {
    return new Moment(millis + duration.value());
  }

  public boolean hasReached(Moment other) {
    return millis >= other.millis;
  }

  public Milliseconds since(Moment earlier) {
    return new Milliseconds(millis - earlier.millis);
  }
}
