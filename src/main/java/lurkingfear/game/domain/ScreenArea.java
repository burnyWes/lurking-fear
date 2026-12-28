package lurkingfear.game.domain;

public record ScreenArea(double left, double top, double width, double height) {

  public ScreenArea {
    if (width <= 0 || height <= 0) {
      throw new IllegalArgumentException("a screen area must have a positive size");
    }
  }

  public boolean contains(TouchSample sample) {
    return sample.x() >= left
        && sample.x() < left + width
        && sample.y() >= top
        && sample.y() < top + height;
  }

  public double shorterSide() {
    return Math.min(width, height);
  }

  public ScreenPoint center() {
    return new ScreenPoint(left + width / 2, top + height / 2);
  }
}
