package lurkingfear.game.domain;

public record ScreenDistance(double pixels) {

  public ScreenDistance {
    if (pixels < 0) {
      throw new IllegalArgumentException("distance must not be negative");
    }
  }

  public boolean isAtMost(ScreenDistance limit) {
    return pixels <= limit.pixels;
  }

  public boolean isAtLeast(ScreenDistance minimum) {
    return pixels >= minimum.pixels;
  }
}
