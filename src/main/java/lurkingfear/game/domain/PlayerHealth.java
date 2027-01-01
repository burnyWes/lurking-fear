package lurkingfear.game.domain;

public record PlayerHealth(int bitesLeft) {

  private static final int BITES_TO_DIE = 3;

  public PlayerHealth {
    if (bitesLeft < 0) {
      throw new IllegalArgumentException("bites left must not be negative");
    }
  }

  public static PlayerHealth full() {
    return new PlayerHealth(BITES_TO_DIE);
  }

  public int maximum() {
    return BITES_TO_DIE;
  }

  public PlayerHealth afterBite() {
    if (isDead()) {
      throw new IllegalStateException("the dead cannot be bitten");
    }
    return new PlayerHealth(bitesLeft - 1);
  }

  public PlayerHealth healed() {
    if (isDead()) {
      throw new IllegalStateException("the dead cannot be healed");
    }
    return full();
  }

  public boolean isFull() {
    return bitesLeft == BITES_TO_DIE;
  }

  public boolean isOnTheBrink() {
    return bitesLeft == 1;
  }

  public boolean isDead() {
    return bitesLeft == 0;
  }
}
