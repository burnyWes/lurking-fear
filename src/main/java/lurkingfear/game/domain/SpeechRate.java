package lurkingfear.game.domain;

public record SpeechRate(int percent) {

  private static final int STEP = 10;
  private static final int SLOWEST = 50;
  private static final int FASTEST = 200;
  private static final int PERCENT_OF_BROWSER_RATE_ONE = 100;

  public static final SpeechRate NORMAL = new SpeechRate(PERCENT_OF_BROWSER_RATE_ONE);

  public SpeechRate {
    if (percent < SLOWEST || percent > FASTEST) {
      throw new IllegalArgumentException("a speech rate lies between 50 and 200 percent");
    }
    if (percent % STEP != 0) {
      throw new IllegalArgumentException("a speech rate moves in steps of 10 percent");
    }
  }

  public SpeechRate faster() {
    return percent == FASTEST ? this : new SpeechRate(percent + STEP);
  }

  public SpeechRate slower() {
    return percent == SLOWEST ? this : new SpeechRate(percent - STEP);
  }

  public double factor() {
    return percent / (double) PERCENT_OF_BROWSER_RATE_ONE;
  }
}
