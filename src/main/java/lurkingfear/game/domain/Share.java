package lurkingfear.game.domain;

import java.util.List;

public record Share(double value) {

  private static final int PERCENT = 100;
  private static final double ROUNDING_SLACK = 1e-9;

  public Share {
    if (value < 0 || value > 1) {
      throw new IllegalArgumentException("a share lies between none and all");
    }
  }

  public static Share of(int part, int whole) {
    if (whole <= 0) {
      throw new IllegalArgumentException("a share needs a whole");
    }
    return new Share((double) part / whole);
  }

  public static Share average(List<Share> shares) {
    if (shares.isEmpty()) {
      throw new IllegalArgumentException("an average needs shares");
    }
    return new Share(shares.stream().mapToDouble(Share::value).average().orElseThrow());
  }

  public int wholePercent() {
    return (int) Math.floor(value * PERCENT + ROUNDING_SLACK);
  }
}
