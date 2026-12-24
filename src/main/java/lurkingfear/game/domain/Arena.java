package lurkingfear.game.domain;

public record Arena(int columns, int rows) {

  private static final double TILE_METERS = 1;
  private static final double TO_TILE_CENTER = 0.5;
  private static final Distance EDGE_CLEARANCE = new Distance(TO_TILE_CENTER * TILE_METERS);

  public Arena {
    if (columns < 1 || rows < 1) {
      throw new IllegalArgumentException("an arena needs at least one tile");
    }
  }

  public static Arena tutorial() {
    return new Arena(3, 20);
  }

  public static Arena arcade() {
    return new Arena(20, 20);
  }

  public boolean contains(Tile tile) {
    return tile.column() < columns && tile.row() < rows;
  }

  public Tile bottomMiddle() {
    return new Tile(columns / 2, 0);
  }

  public Tile topMiddle() {
    return new Tile(columns / 2, rows - 1);
  }

  public Position middle() {
    return new Position(widthMeters() / 2, depthMeters() / 2);
  }

  public Position edgeSpotFacing(Position from, Angle direction) {
    Position wallHit = wallHitFrom(from, direction);
    return wallHit.towards(from, EDGE_CLEARANCE);
  }

  public Position pushedAway(Position from, Position target, Distance push) {
    Position edgeSpot = edgeSpotFacing(from, from.bearingTo(target));
    Distance roomToTheEdge = from.distanceTo(edgeSpot).reducedBy(from.distanceTo(target));
    return target.awayFrom(from, push.shorterOf(roomToTheEdge));
  }

  public Position wallHitFrom(Position origin, Angle aim) {
    if (!encloses(origin)) {
      throw new IllegalArgumentException("a shot must start inside the arena");
    }
    double rightward = Math.sin(aim.radians());
    double ahead = Math.cos(aim.radians());
    double toSideWall = rayLengthTo(origin.rightMeters(), rightward, widthMeters());
    double toFrontOrBackWall = rayLengthTo(origin.aheadMeters(), ahead, depthMeters());
    if (toSideWall <= toFrontOrBackWall) {
      return new Position(
          wallAt(rightward, widthMeters()), origin.aheadMeters() + toSideWall * ahead);
    }
    return new Position(
        origin.rightMeters() + toFrontOrBackWall * rightward, wallAt(ahead, depthMeters()));
  }

  public Position centerOf(Tile tile) {
    if (!contains(tile)) {
      throw new IllegalArgumentException("tile lies outside the arena");
    }
    return new Position(
        (tile.column() + TO_TILE_CENTER) * TILE_METERS,
        (tile.row() + TO_TILE_CENTER) * TILE_METERS);
  }

  private boolean encloses(Position position) {
    return position.rightMeters() >= 0
        && position.rightMeters() <= widthMeters()
        && position.aheadMeters() >= 0
        && position.aheadMeters() <= depthMeters();
  }

  private double widthMeters() {
    return columns * TILE_METERS;
  }

  private double depthMeters() {
    return rows * TILE_METERS;
  }

  private static double rayLengthTo(double start, double step, double farWall) {
    if (step > 0) {
      return (farWall - start) / step;
    }
    if (step < 0) {
      return -start / step;
    }
    return Double.POSITIVE_INFINITY;
  }

  private static double wallAt(double step, double farWall) {
    return step > 0 ? farWall : 0;
  }
}
