package lurkingfear.game.domain;

public record DogKind(Speed pace, int fewestHits, int mostHits) implements EnemyBlueprint {

  public DogKind {
    if (pace.isStationary()) {
      throw new IllegalArgumentException("a dog never stands still");
    }
    if (fewestHits < 1) {
      throw new IllegalArgumentException("a dog must take at least one hit");
    }
    if (mostHits < fewestHits) {
      throw new IllegalArgumentException("the most hits must not be fewer than the fewest");
    }
  }

  public static DogKind arcade() {
    return new DogKind(new Speed(2), 3, 5);
  }

  @Override
  public Enemy appear(Position spot, Moment now, Randomness randomness) {
    return Dog.appear(spot, this, now, randomness);
  }

  public int lifePoints(Randomness randomness) {
    return randomness.wholeNumberBetween(fewestHits, mostHits);
  }
}
