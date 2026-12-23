package lurkingfear.game.domain;

public record Volume(int percent) {

  private static final int STEP = 10;
  private static final int MAXIMUM = 100;

  public static final Volume SILENT = new Volume(0);
  public static final Volume FULL = new Volume(MAXIMUM);

  public Volume {
    if (percent < 0 || percent > MAXIMUM) {
      throw new IllegalArgumentException("a volume lies between 0 and 100 percent");
    }
    if (percent % STEP != 0) {
      throw new IllegalArgumentException("a volume moves in steps of 10 percent");
    }
  }

  public Volume louder() {
    return percent == MAXIMUM ? this : new Volume(percent + STEP);
  }

  public Volume quieter(Volume floor) {
    return percent <= floor.percent ? this : new Volume(percent - STEP);
  }

  public double fraction() {
    return percent / (double) MAXIMUM;
  }
}
