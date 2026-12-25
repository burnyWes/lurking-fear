package lurkingfear.game.application;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import lurkingfear.game.domain.CalendarDate;
import lurkingfear.game.domain.Highscore;
import lurkingfear.game.domain.Milliseconds;
import lurkingfear.game.domain.Mood;
import lurkingfear.game.domain.RecordRow;
import lurkingfear.game.domain.RoundEnding;
import lurkingfear.game.domain.RoundStatistics;
import org.junit.jupiter.api.Test;

class ShownRecordTest {

  private static final CalendarDate CHRISTMAS_EVE = new CalendarDate(24, 12, 2026);

  @Test
  void shows_the_record_as_six_rows() {
    assertThat(ShownRecord.rowsOf(recordLasting(204_000, CHRISTMAS_EVE), Mood.SCARY))
        .containsExactly(
            new RecordRow("Zombies", "12"),
            new RecordRow("Dauer", "3:24"),
            new RecordRow("Schüsse", "31"),
            new RecordRow("Treffer", "20"),
            new RecordRow("Kopfschüsse", "4"),
            new RecordRow("Datum", "24.12.2026"));
  }

  @Test
  void names_the_enemies_and_headshots_by_mood() {
    List<RecordRow> rows = ShownRecord.rowsOf(recordLasting(204_000, CHRISTMAS_EVE), Mood.CUTE);

    assertThat(rows)
        .extracting(RecordRow::label)
        .containsExactly("Einhörner", "Dauer", "Schüsse", "Treffer", "Herztreffer", "Datum");
  }

  @Test
  void shows_the_duration_as_minutes_and_seconds() {
    assertThat(durationShownFor(204_000)).isEqualTo("3:24");
    assertThat(durationShownFor(45_000)).isEqualTo("0:45");
    assertThat(durationShownFor(4_499)).isEqualTo("0:04");
    assertThat(durationShownFor(4_500)).isEqualTo("0:05");
  }

  @Test
  void shows_the_date_with_leading_zeros() {
    List<RecordRow> rows =
        ShownRecord.rowsOf(recordLasting(204_000, new CalendarDate(5, 1, 2027)), Mood.SCARY);

    assertThat(rows.getLast()).isEqualTo(new RecordRow("Datum", "05.01.2027"));
  }

  private static String durationShownFor(long millis) {
    return ShownRecord.rowsOf(recordLasting(millis, CHRISTMAS_EVE), Mood.SCARY).get(1).value();
  }

  private static Highscore recordLasting(long millis, CalendarDate achievedOn) {
    return new Highscore(
        new RoundStatistics(RoundEnding.PLAYER_KILLED, 12, new Milliseconds(millis), 31, 20, 4),
        achievedOn);
  }
}
