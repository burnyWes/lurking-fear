package lurkingfear.game.domain;

import java.util.Random;

public final class SeededRandomness implements Randomness {

  private final Random random;

  public SeededRandomness(long seed) {
    this.random = new Random(seed);
  }

  @Override
  public double fraction() {
    return random.nextDouble();
  }
}
