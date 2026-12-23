package lurkingfear.game.domain;

public record Distance(double meters) {

  public Distance {
    if (meters < 0) {
      throw new IllegalArgumentException("distance must not be negative");
    }
  }

  public Distance shorterOf(Distance other) {
    return meters <= other.meters ? this : other;
  }

  public Distance reducedBy(Distance other) {
    return new Distance(Math.max(0, meters - other.meters));
  }

  public boolean isShorterThan(Distance other) {
    return meters < other.meters;
  }
}
