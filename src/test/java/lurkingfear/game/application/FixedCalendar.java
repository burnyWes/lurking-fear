package lurkingfear.game.application;

import lurkingfear.game.domain.Calendar;
import lurkingfear.game.domain.CalendarDate;

final class FixedCalendar implements Calendar {

  private final CalendarDate today;

  FixedCalendar(CalendarDate today) {
    this.today = today;
  }

  @Override
  public CalendarDate today() {
    return today;
  }
}
