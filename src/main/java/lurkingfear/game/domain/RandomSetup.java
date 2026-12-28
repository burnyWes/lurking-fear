package lurkingfear.game.domain;

import java.util.Objects;

public record RandomSetup(LevelSize size, ZombieCount zombies) {

  private static final RandomSetup DEFAULTS =
      new RandomSetup(LevelSize.MEDIUM, new ZombieCount.Exact(3));

  public RandomSetup {
    Objects.requireNonNull(size);
    Objects.requireNonNull(zombies);
    if (!zombies.cappedTo(size).equals(zombies)) {
      throw new IllegalArgumentException("more zombies than the level size allows");
    }
  }

  public static RandomSetup defaults() {
    return DEFAULTS;
  }

  public RandomSetup withLargerSize() {
    return new RandomSetup(size.larger(), zombies);
  }

  public RandomSetup withSmallerSize() {
    LevelSize smaller = size.smaller();
    return new RandomSetup(smaller, zombies.cappedTo(smaller));
  }

  public RandomSetup withMoreZombies() {
    return new RandomSetup(size, zombies.next(size));
  }

  public RandomSetup withFewerZombies() {
    return new RandomSetup(size, zombies.previous(size));
  }

  public int rollZombies(Randomness randomness) {
    return zombies.resolve(size, randomness);
  }
}
