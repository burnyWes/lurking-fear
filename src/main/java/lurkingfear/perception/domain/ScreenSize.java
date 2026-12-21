package lurkingfear.perception.domain;

public record ScreenSize(double width, double height) {

  public ScreenSize {
    if (width <= 0 || height <= 0) {
      throw new IllegalArgumentException("screen must have a positive size");
    }
  }

  public boolean isInUpperHalf(TouchSample sample) {
    return sample.y() < height / 2;
  }
}
