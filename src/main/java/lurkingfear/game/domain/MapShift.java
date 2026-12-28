package lurkingfear.game.domain;

public record MapShift(int rightward, int ahead) {

  public MapShift {
    if (Math.abs(rightward) > 1 || Math.abs(ahead) > 1) {
      throw new IllegalArgumentException("a map shift points one step at most in each direction");
    }
  }

  public static MapShift none() {
    return new MapShift(0, 0);
  }

  public boolean isNone() {
    return rightward == 0 && ahead == 0;
  }
}
