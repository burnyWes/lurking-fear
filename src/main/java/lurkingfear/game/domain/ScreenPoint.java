package lurkingfear.game.domain;

public record ScreenPoint(double x, double y) {

  public static ScreenPoint between(TouchSample one, TouchSample other) {
    return new ScreenPoint((one.x() + other.x()) / 2, (one.y() + other.y()) / 2);
  }
}
