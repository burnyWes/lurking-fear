package lurkingfear.game.domain;

import java.util.Optional;

public record WallShade(double centerShare, double widthShare, double opacity, double heightShare) {

  private static final double NARROWEST = 0.2;
  private static final double WALL_HEIGHT_SHARE = 1;
  private static final double MEDIUM_HEIGHT_SHARE = 2.0 / 3;
  private static final double SMALL_HEIGHT_SHARE = 1.0 / 3;

  public static Optional<WallShade> of(WallHum hum, Position listener, Heading heading) {
    ScreenBearing bearing = ScreenBearing.of(listener, hum.source(), heading);
    double loudness = hum.loudness().fraction();
    double opacity = loudness * bearing.visibility();
    if (opacity <= 0) {
      return Optional.empty();
    }
    return Optional.of(
        new WallShade(
            bearing.share(),
            NARROWEST + (1 - NARROWEST) * loudness,
            opacity,
            heightShareOf(hum.barrier())));
  }

  private static double heightShareOf(Barrier barrier) {
    return switch (barrier) {
      case WALL -> WALL_HEIGHT_SHARE;
      case MEDIUM -> MEDIUM_HEIGHT_SHARE;
      case SMALL -> SMALL_HEIGHT_SHARE;
    };
  }
}
