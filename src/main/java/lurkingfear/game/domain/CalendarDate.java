package lurkingfear.game.domain;

public record CalendarDate(int day, int month, int year) {

  private static final int LAST_MONTH = 12;
  private static final int LAST_DAY = 31;

  public CalendarDate {
    if (month < 1 || month > LAST_MONTH) {
      throw new IllegalArgumentException("a month lies between 1 and 12");
    }
    if (day < 1 || day > LAST_DAY) {
      throw new IllegalArgumentException("a day lies between 1 and 31");
    }
  }
}
