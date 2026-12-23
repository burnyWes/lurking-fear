package lurkingfear.game.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

class CalendarDateTest {

  @Test
  void holds_day_month_and_year() {
    CalendarDate christmasEve = new CalendarDate(24, 12, 2026);

    assertThat(christmasEve.day()).isEqualTo(24);
    assertThat(christmasEve.month()).isEqualTo(12);
    assertThat(christmasEve.year()).isEqualTo(2026);
  }

  @Test
  void has_months_from_one_to_twelve() {
    assertThatThrownBy(() -> new CalendarDate(1, 0, 2026))
        .isInstanceOf(IllegalArgumentException.class);
    assertThatThrownBy(() -> new CalendarDate(1, 13, 2026))
        .isInstanceOf(IllegalArgumentException.class);
    assertThat(new CalendarDate(1, 1, 2026).month()).isEqualTo(1);
  }

  @Test
  void has_days_from_one_to_thirty_one() {
    assertThatThrownBy(() -> new CalendarDate(0, 1, 2026))
        .isInstanceOf(IllegalArgumentException.class);
    assertThatThrownBy(() -> new CalendarDate(32, 1, 2026))
        .isInstanceOf(IllegalArgumentException.class);
    assertThat(new CalendarDate(31, 1, 2026).day()).isEqualTo(31);
  }
}
