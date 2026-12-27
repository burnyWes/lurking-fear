package lurkingfear.game.domain;

public record Stride(Position reached, boolean blocked) {

  public static Stride standingAt(Position position) {
    return new Stride(position, false);
  }
}
