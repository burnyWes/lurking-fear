package lurkingfear.game.domain;

public record WallFace(Position start, Position end, Side floorSide, Barrier barrier) {

  private static final double JUST_BEFORE_THE_FACE_METERS = 0.001;

  public enum Side {
    NORTH(0, 1),
    EAST(1, 0),
    SOUTH(0, -1),
    WEST(-1, 0);

    private final int rightward;
    private final int ahead;

    Side(int rightward, int ahead) {
      this.rightward = rightward;
      this.ahead = ahead;
    }

    int rightward() {
      return rightward;
    }

    int ahead() {
      return ahead;
    }
  }

  public Position nearestPointTo(Position listener) {
    return new Position(
        clamp(listener.rightMeters(), start.rightMeters(), end.rightMeters()),
        clamp(listener.aheadMeters(), start.aheadMeters(), end.aheadMeters()));
  }

  public Position justBefore(Position onTheFace) {
    return new Position(
        onTheFace.rightMeters() + floorSide.rightward() * JUST_BEFORE_THE_FACE_METERS,
        onTheFace.aheadMeters() + floorSide.ahead() * JUST_BEFORE_THE_FACE_METERS);
  }

  private static double clamp(double value, double low, double high) {
    return Math.max(Math.min(low, high), Math.min(Math.max(low, high), value));
  }
}
