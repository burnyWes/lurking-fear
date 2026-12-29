package lurkingfear.game.domain;

import java.util.Objects;

public record RandomSetup(LevelSize size, EnemyCount zombies, EnemyCount dogs) {

  private static final EnemyCount NONE = new EnemyCount.Exact(0);
  private static final RandomSetup DEFAULTS =
      new RandomSetup(LevelSize.MEDIUM, new EnemyCount.Exact(3), NONE);

  public RandomSetup {
    Objects.requireNonNull(size);
    Objects.requireNonNull(zombies);
    Objects.requireNonNull(dogs);
    if (!zombies.cappedTo(EnemyKind.ZOMBIE, size).equals(zombies)) {
      throw new IllegalArgumentException("more zombies than the level size allows");
    }
    if (!dogs.cappedTo(EnemyKind.DOG, size).equals(dogs)) {
      throw new IllegalArgumentException("more dogs than the level size allows");
    }
  }

  public RandomSetup(LevelSize size, EnemyCount zombies) {
    this(size, zombies, NONE);
  }

  public static RandomSetup defaults() {
    return DEFAULTS;
  }

  public RandomSetup withLargerSize() {
    return new RandomSetup(size.larger(), zombies, dogs);
  }

  public RandomSetup withSmallerSize() {
    LevelSize smaller = size.smaller();
    return new RandomSetup(
        smaller,
        zombies.cappedTo(EnemyKind.ZOMBIE, smaller),
        dogs.cappedTo(EnemyKind.DOG, smaller));
  }

  public RandomSetup withMoreZombies() {
    return new RandomSetup(size, zombies.next(EnemyKind.ZOMBIE, size), dogs);
  }

  public RandomSetup withFewerZombies() {
    return new RandomSetup(size, zombies.previous(EnemyKind.ZOMBIE, size), dogs);
  }

  public RandomSetup withMoreDogs() {
    return new RandomSetup(size, zombies, dogs.next(EnemyKind.DOG, size));
  }

  public RandomSetup withFewerDogs() {
    return new RandomSetup(size, zombies, dogs.previous(EnemyKind.DOG, size));
  }

  public EnemyCount countOf(EnemyKind kind) {
    return switch (kind) {
      case ZOMBIE -> zombies;
      case DOG -> dogs;
    };
  }

  public int rollZombies(Randomness randomness) {
    return zombies.resolve(EnemyKind.ZOMBIE, size, randomness);
  }

  public int rollDogs(Randomness randomness) {
    return dogs.resolve(EnemyKind.DOG, size, randomness);
  }
}
