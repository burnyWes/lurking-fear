package lurkingfear.game.domain;

import java.util.Optional;

public record ZombieKind(Speed pace, int fewestHits, int mostHits, Optional<ZombieRevival> revival)
    implements EnemyBlueprint {

  public ZombieKind {
    if (fewestHits < 1) {
      throw new IllegalArgumentException("a zombie must take at least one hit");
    }
    if (mostHits < fewestHits) {
      throw new IllegalArgumentException("the most hits must not be fewer than the fewest");
    }
  }

  public static ZombieKind tutorial() {
    return new ZombieKind(new Speed(0), 3, 3, Optional.empty());
  }

  public static ZombieKind arcade() {
    return new ZombieKind(new Speed(0.5), 4, 8, Optional.empty());
  }

  public ZombieKind withRevival(ZombieRevival rising) {
    return new ZombieKind(pace, fewestHits, mostHits, Optional.of(rising));
  }

  @Override
  public Enemy appear(Position spot, Moment now, Randomness randomness) {
    return Zombie.appear(spot, this, now, randomness);
  }

  public int lifePoints(Randomness randomness) {
    return randomness.wholeNumberBetween(fewestHits, mostHits);
  }
}
