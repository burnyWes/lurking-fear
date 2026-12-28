package lurkingfear.game.domain;

public enum Rank {
  S(0.90),
  A(0.75),
  B(0.60),
  C(0.40),
  D(0);

  private final double lowestShare;

  Rank(double lowestShare) {
    this.lowestShare = lowestShare;
  }

  public static Rank of(Share share) {
    for (Rank rank : values()) {
      if (share.value() >= rank.lowestShare) {
        return rank;
      }
    }
    return D;
  }

  public String letter() {
    return name();
  }
}
