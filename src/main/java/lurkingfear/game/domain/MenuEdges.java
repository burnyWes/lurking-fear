package lurkingfear.game.domain;

public record MenuEdges(boolean moreToTheLeft, boolean moreToTheRight) {

  public static final MenuEdges NONE = new MenuEdges(false, false);

  public boolean any() {
    return moreToTheLeft || moreToTheRight;
  }
}
