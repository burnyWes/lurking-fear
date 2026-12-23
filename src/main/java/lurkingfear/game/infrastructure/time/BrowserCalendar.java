package lurkingfear.game.infrastructure.time;

import lurkingfear.game.domain.Calendar;
import lurkingfear.game.domain.CalendarDate;
import org.teavm.jso.JSBody;

public final class BrowserCalendar implements Calendar {

  private static final int YEAR_FACTOR = 10_000;
  private static final int MONTH_FACTOR = 100;

  @Override
  public CalendarDate today() {
    int yearMonthDay = localYearMonthDay();
    return new CalendarDate(
        yearMonthDay % MONTH_FACTOR,
        yearMonthDay / MONTH_FACTOR % MONTH_FACTOR,
        yearMonthDay / YEAR_FACTOR);
  }

  @JSBody(
      script =
          "var now = new Date();"
              + " return now.getFullYear() * 10000 + (now.getMonth() + 1) * 100 + now.getDate();")
  private static native int localYearMonthDay();
}
