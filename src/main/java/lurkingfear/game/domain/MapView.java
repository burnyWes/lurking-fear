package lurkingfear.game.domain;

import java.util.Objects;
import java.util.Optional;

public record MapView(double tilesAcross, Position center) {

  public static final double CLOSEST_TILES_ACROSS = 3;
  public static final double FARTHEST_TILES_ACROSS = 10;
  private static final double STANDARD_TILES_ACROSS = 5;

  public MapView {
    if (tilesAcross < CLOSEST_TILES_ACROSS || tilesAcross > FARTHEST_TILES_ACROSS) {
      throw new IllegalArgumentException("the zoom must lie between 3 and 10 tiles across");
    }
    Objects.requireNonNull(center);
  }

  public static MapView standard() {
    return new MapView(STANDARD_TILES_ACROSS, new Position(0, 0));
  }

  public MapView centeredOn(Position point) {
    return new MapView(tilesAcross, point);
  }

  public MapView panned(
      double rightwardPixels, double downwardPixels, ScreenArea frame, TileBounds bounds) {
    double metersPerPixel = metersPerPixelIn(frame);
    Position moved =
        new Position(
            center.rightMeters() - rightwardPixels * metersPerPixel,
            center.aheadMeters() + downwardPixels * metersPerPixel);
    return new MapView(tilesAcross, bounds.clamp(moved));
  }

  public MapView shifted(double rightMeters, double aheadMeters, TileBounds bounds) {
    Position moved =
        new Position(center.rightMeters() + rightMeters, center.aheadMeters() + aheadMeters);
    return new MapView(tilesAcross, bounds.clamp(moved));
  }

  public MapView zoomed(double tilesAcrossDelta, TileBounds bounds) {
    return new MapView(withinZoomLimits(tilesAcross + tilesAcrossDelta), bounds.clamp(center));
  }

  public MapView pinched(
      ScreenPoint midpointBefore,
      ScreenPoint midpointAfter,
      double spread,
      ScreenArea frame,
      TileBounds bounds) {
    if (spread <= 0) {
      throw new IllegalArgumentException("a pinch must spread by a positive factor");
    }
    MapView zoomed = new MapView(withinZoomLimits(tilesAcross / spread), center);
    Position held = pointUnder(midpointBefore, frame);
    Position landed = zoomed.pointUnder(midpointAfter, frame);
    Position shifted =
        new Position(
            center.rightMeters() + held.rightMeters() - landed.rightMeters(),
            center.aheadMeters() + held.aheadMeters() - landed.aheadMeters());
    return zoomed.centeredOn(bounds.clamp(shifted));
  }

  public Position pointUnder(ScreenPoint point, ScreenArea frame) {
    double metersPerPixel = metersPerPixelIn(frame);
    ScreenPoint middle = frame.center();
    return new Position(
        center.rightMeters() + (point.x() - middle.x()) * metersPerPixel,
        center.aheadMeters() - (point.y() - middle.y()) * metersPerPixel);
  }

  public Optional<Sound> zoomSoundTowards(MapView next) {
    double wholeTilesNow = Math.floor(tilesAcross);
    double wholeTilesNext = Math.floor(next.tilesAcross);
    if (wholeTilesNext < wholeTilesNow) {
      return Optional.of(Sound.MAP_ZOOM_IN);
    }
    if (wholeTilesNext > wholeTilesNow) {
      return Optional.of(Sound.MAP_ZOOM_OUT);
    }
    return Optional.empty();
  }

  private static double withinZoomLimits(double tiles) {
    return Math.max(CLOSEST_TILES_ACROSS, Math.min(FARTHEST_TILES_ACROSS, tiles));
  }

  private double metersPerPixelIn(ScreenArea frame) {
    return tilesAcross / frame.shorterSide();
  }
}
