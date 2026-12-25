package lurkingfear.game.application;

import java.util.List;
import lurkingfear.game.domain.CalendarDate;
import lurkingfear.game.domain.Highscore;
import lurkingfear.game.domain.Milliseconds;
import lurkingfear.game.domain.Mood;
import lurkingfear.game.domain.RecordRow;
import lurkingfear.game.domain.RoundStatistics;

final class ShownRecord {

  static final String HEADING = "Highscore";
  static final String NO_RECORD = "Noch kein Highscore.";

  private static final long SECONDS_PER_MINUTE = 60;

  private ShownRecord() {}

  static List<RecordRow> rowsOf(Highscore highscore, Mood mood) {
    RoundStatistics round = highscore.round();
    return List.of(
        new RecordRow(enemiesOf(mood), String.valueOf(round.zombiesKilled())),
        new RecordRow("Dauer", durationOf(round.duration())),
        new RecordRow("Schüsse", String.valueOf(round.shotsFired())),
        new RecordRow("Treffer", String.valueOf(round.hits())),
        new RecordRow(headshotsOf(mood), String.valueOf(round.headshots())),
        new RecordRow("Datum", dateOf(highscore.achievedOn())));
  }

  private static String enemiesOf(Mood mood) {
    return switch (mood) {
      case SCARY -> "Zombies";
      case CUTE -> "Einhörner";
    };
  }

  private static String headshotsOf(Mood mood) {
    return switch (mood) {
      case SCARY -> "Kopfschüsse";
      case CUTE -> "Herztreffer";
    };
  }

  private static String durationOf(Milliseconds duration) {
    long totalSeconds = SpokenStatistics.roundedSecondsOf(duration);
    return totalSeconds / SECONDS_PER_MINUTE + ":" + twoDigits(totalSeconds % SECONDS_PER_MINUTE);
  }

  private static String dateOf(CalendarDate date) {
    return twoDigits(date.day()) + "." + twoDigits(date.month()) + "." + date.year();
  }

  private static String twoDigits(long value) {
    return value < 10 ? "0" + value : String.valueOf(value);
  }
}
