package lurkingfear.game.infrastructure.random;

import java.util.Random;
import lurkingfear.game.domain.Randomness;

public final class JavaRandomness implements Randomness {

  private final Random random = new Random();

  @Override
  public double fraction() {
    return random.nextDouble();
  }
}
