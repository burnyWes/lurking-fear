package lurkingfear.game.domain;

import java.util.Optional;

public record WallShade(double centerShare, double widthShare, double opacity) {

  private static final double NARROWEST = 0.2;

  public static Optional<WallShade> of(WallHum hum, Position listener, Heading heading) {
    ScreenBearing bearing = ScreenBearing.of(listener, hum.source(), heading);
    double loudness = hum.loudness().fraction();
    double opacity = loudness * bearing.visibility();
    if (opacity <= 0) {
      return Optional.empty();
    }
    return Optional.of(
        new WallShade(bearing.share(), NARROWEST + (1 - NARROWEST) * loudness, opacity));
  }
}
