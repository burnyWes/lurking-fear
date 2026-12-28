package lurkingfear.game.application;

import java.util.ArrayList;
import java.util.List;
import lurkingfear.game.domain.CalendarDate;
import lurkingfear.game.domain.EnemyKind;
import lurkingfear.game.domain.Highscore;
import lurkingfear.game.domain.Kills;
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
    List<RecordRow> rows = new ArrayList<>(rowsOf(highscore.round(), mood));
    rows.add(new RecordRow("Datum", dateOf(highscore.achievedOn())));
    return List.copyOf(rows);
  }

  static List<RecordRow> rowsOf(RoundStatistics round, Mood mood) {
    return rowsOf(round, mood, killRowsOf(round.kills(), mood));
  }

  static List<RecordRow> rowsOf(RoundStatistics round, Mood mood, PlayedLevel level) {
    if (level instanceof PlayedLevel.Random random) {
      RecordRow zombies =
          new RecordRow(
              EnemyNames.of(EnemyKind.ZOMBIE, mood).plural(),
              round.kills().countOf(EnemyKind.ZOMBIE) + " von " + random.zombiesInAll());
      return rowsOf(round, mood, List.of(zombies));
    }
    return rowsOf(round, mood);
  }

  private static List<RecordRow> rowsOf(RoundStatistics round, Mood mood, List<RecordRow> kills) {
    List<RecordRow> rows = new ArrayList<>(kills);
    rows.add(new RecordRow("Dauer", durationOf(round.duration())));
    rows.add(new RecordRow("Schüsse", String.valueOf(round.shotsFired())));
    rows.add(new RecordRow("Treffer", String.valueOf(round.hits())));
    rows.add(new RecordRow(headshotsOf(mood), String.valueOf(round.headshots())));
    return List.copyOf(rows);
  }

  private static List<RecordRow> killRowsOf(Kills kills, Mood mood) {
    List<RecordRow> rows = new ArrayList<>();
    rows.add(new RecordRow(EnemyNames.ALL_ENEMIES, String.valueOf(kills.total())));
    kills
        .countedKinds()
        .forEach(kind ->
            rows.add(
                new RecordRow(
                    EnemyNames.of(kind, mood).plural(), String.valueOf(kills.countOf(kind)))));
    return rows;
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
