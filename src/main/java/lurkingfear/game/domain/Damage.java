package lurkingfear.game.domain;

public record Damage(int lifePoints) {

  public Damage {
    if (lifePoints < 1) {
      throw new IllegalArgumentException("damage must take at least one life point");
    }
  }
}
