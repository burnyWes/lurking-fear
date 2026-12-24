package lurkingfear.game.domain;

public enum ColorScheme {
  NORMAL,
  INVERTED;

  public ColorScheme toggled() {
    return this == NORMAL ? INVERTED : NORMAL;
  }
}
