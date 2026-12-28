package lurkingfear.game.domain;

public enum DirectionStyle {
  COMPASS,
  RELATIVE;

  public DirectionStyle toggled() {
    return this == COMPASS ? RELATIVE : COMPASS;
  }
}
