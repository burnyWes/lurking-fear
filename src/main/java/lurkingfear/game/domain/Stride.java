package lurkingfear.game.domain;

public record Stride(Position reached, boolean blocked, boolean headOn) {

  public static Stride standingAt(Position position) {
    return new Stride(position, false, false);
  }
}
