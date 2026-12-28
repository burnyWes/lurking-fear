package lurkingfear.game.domain;

public record ScreenSize(double width, double height) {

  public ScreenSize {
    if (width <= 0 || height <= 0) {
      throw new IllegalArgumentException("screen must have a positive size");
    }
  }

  public boolean isInTopQuarter(TouchSample sample) {
    return sample.y() < height / 4;
  }

  public boolean isInBottomQuarter(TouchSample sample) {
    return sample.y() >= height - height / 4;
  }

  public boolean isInUpperHalf(TouchSample sample) {
    return sample.y() < height / 2;
  }
}
