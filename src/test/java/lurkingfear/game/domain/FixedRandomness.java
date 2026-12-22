package lurkingfear.game.domain;

public final class FixedRandomness implements Randomness {

  private double fraction;

  public FixedRandomness(double fraction) {
    this.fraction = fraction;
  }

  public void settleOn(double fraction) {
    this.fraction = fraction;
  }

  @Override
  public double fraction() {
    return fraction;
  }
}
