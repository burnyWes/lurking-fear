package lurkingfear.game.domain;

public record ZombieKind(Speed pace, int fewestHits, int mostHits) implements EnemyBlueprint {

  public ZombieKind {
    if (fewestHits < 1) {
      throw new IllegalArgumentException("a zombie must take at least one hit");
    }
    if (mostHits < fewestHits) {
      throw new IllegalArgumentException("the most hits must not be fewer than the fewest");
    }
  }

  public static ZombieKind tutorial() {
    return new ZombieKind(new Speed(0), 3, 3);
  }

  public static ZombieKind arcade() {
    return new ZombieKind(new Speed(0.5), 4, 8);
  }

  @Override
  public Enemy appear(Position spot, Moment now, Randomness randomness) {
    return Zombie.appear(spot, this, now, randomness);
  }

  public int lifePoints(Randomness randomness) {
    return randomness.wholeNumberBetween(fewestHits, mostHits);
  }
}
