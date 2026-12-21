package lurkingfear.perception.domain;

public record Distance(double pixels) {

  public Distance {
    if (pixels < 0) {
      throw new IllegalArgumentException("distance must not be negative");
    }
  }

  public boolean isAtMost(Distance limit) {
    return pixels <= limit.pixels;
  }

  public boolean isAtLeast(Distance minimum) {
    return pixels >= minimum.pixels;
  }
}
