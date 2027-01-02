package lurkingfear.game.domain;

public record Nearness(double fraction) {

  public static final Nearness NONE = new Nearness(0);
  public static final Nearness FULL = new Nearness(1);

  public Nearness {
    if (fraction < 0 || fraction > 1) {
      throw new IllegalArgumentException("nearness must lie between none and full");
    }
  }

  public boolean isNone() {
    return fraction == 0;
  }

  public Loudness loudness() {
    return new Loudness(fraction * fraction);
  }
}
