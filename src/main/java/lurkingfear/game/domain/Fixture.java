package lurkingfear.game.domain;

import java.util.List;

public record Fixture(FixtureKind kind, Position spot) {

  public static final Distance HEARD_UP_TO = new Distance(8);
  public static final Distance BROKEN_WINDOW_HEARD_UP_TO = new Distance(12);

  private static final double TO_TILE_CENTER = 0.5;
  private static final double HALF_WINDOW_WIDTH_METERS = 0.4;
  private static final double MEASURING_TOLERANCE_METERS = 1e-9;

  public static Fixture window(Tile tile, WallFace.Side side) {
    Position center = centerOf(tile);
    return new Fixture(
        FixtureKind.WINDOW,
        new Position(
            center.rightMeters() + side.rightward() * TO_TILE_CENTER,
            center.aheadMeters() + side.ahead() * TO_TILE_CENTER));
  }

  public static Fixture neonTube(Tile tile) {
    return new Fixture(FixtureKind.NEON_TUBE, centerOf(tile));
  }

  public static Fixture drip(Tile tile) {
    return new Fixture(FixtureKind.DRIP, centerOf(tile));
  }

  public Loudness loudnessFor(Position listener) {
    return loudnessFor(listener, HEARD_UP_TO);
  }

  public Loudness loudnessFor(Position listener, Distance heardUpTo) {
    double apart = listener.distanceTo(spot).meters();
    return new Loudness(Math.max(0, 1 - apart / heardUpTo.meters()));
  }

  public List<Position> windowEdges() {
    if (kind != FixtureKind.WINDOW) {
      throw new IllegalStateException("only a window has edges: " + this);
    }
    if (runsFromNorthToSouth()) {
      return List.of(
          new Position(spot.rightMeters(), spot.aheadMeters() - HALF_WINDOW_WIDTH_METERS),
          new Position(spot.rightMeters(), spot.aheadMeters() + HALF_WINDOW_WIDTH_METERS));
    }
    return List.of(
        new Position(spot.rightMeters() - HALF_WINDOW_WIDTH_METERS, spot.aheadMeters()),
        new Position(spot.rightMeters() + HALF_WINDOW_WIDTH_METERS, spot.aheadMeters()));
  }

  private boolean runsFromNorthToSouth() {
    return Math.abs(spot.rightMeters() - Math.rint(spot.rightMeters()))
        < MEASURING_TOLERANCE_METERS;
  }

  private static Position centerOf(Tile tile) {
    return new Position(tile.column() + TO_TILE_CENTER, tile.row() + TO_TILE_CENTER);
  }
}
