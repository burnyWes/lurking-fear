package lurkingfear.game.domain;

import java.util.Optional;

public record WallShade(double centerShare, double widthShare, double opacity) {

  private static final double SIDE_DEGREES = 90;
  private static final double FADED_DEGREES = 110;
  private static final double MIDDLE = 0.5;
  private static final double NARROWEST = 0.2;

  public static Optional<WallShade> of(WallHum hum, Position listener, Heading heading) {
    Angle offset = listener.bearingTo(hum.source()).minus(heading.direction());
    double loudness = hum.loudness().fraction();
    double opacity = loudness * visibilityAt(offset);
    if (opacity <= 0) {
      return Optional.empty();
    }
    return Optional.of(
        new WallShade(centerShareAt(offset), NARROWEST + (1 - NARROWEST) * loudness, opacity));
  }

  private static double centerShareAt(Angle offset) {
    double sideShare = clamped(offset.degrees() / SIDE_DEGREES, -1);
    return MIDDLE + MIDDLE * sideShare;
  }

  private static double visibilityAt(Angle offset) {
    double beyondSide = offset.magnitude() - SIDE_DEGREES;
    return 1 - clamped(beyondSide / (FADED_DEGREES - SIDE_DEGREES), 0);
  }

  private static double clamped(double value, double lowest) {
    return Math.max(lowest, Math.min(1, value));
  }
}
