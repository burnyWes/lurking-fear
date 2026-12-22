package lurkingfear.game.domain;

public record Distance(double meters) {

  public Distance {
    if (meters < 0) {
      throw new IllegalArgumentException("distance must not be negative");
    }
  }
}
