package lurkingfear.game.domain;

public record Loudness(double fraction) {

  public static final Loudness SILENT = new Loudness(0);
  public static final Loudness FULL = new Loudness(1);

  public Loudness {
    if (fraction < 0 || fraction > 1) {
      throw new IllegalArgumentException("loudness must lie between silent and full");
    }
  }

  public boolean isSilent() {
    return fraction == 0;
  }
}
