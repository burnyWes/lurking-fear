package lurkingfear.game.domain;

public record RoomSize(int widthMeters, int depthMeters) {

  public RoomSize {
    if (widthMeters < 1 || depthMeters < 1) {
      throw new IllegalArgumentException("a room measures at least one meter each way");
    }
  }
}
