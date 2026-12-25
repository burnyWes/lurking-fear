package lurkingfear.game.application;

import java.util.List;
import lurkingfear.game.domain.EnemyKind;
import lurkingfear.game.domain.Kills;
import lurkingfear.game.domain.Milliseconds;
import lurkingfear.game.domain.Mood;
import lurkingfear.game.domain.RoundEnding;
import lurkingfear.game.domain.RoundStatistics;

final class SpokenStatistics {

  private static final long MILLIS_PER_SECOND = 1000;
  private static final long SECONDS_PER_MINUTE = 60;

  private SpokenStatistics() {}

  private static final String NEW_HIGHSCORE = "Neuer Highscore! ";
  private static final String NO_ENEMIES = "Keine " + EnemyNames.ALL_ENEMIES;

  static String of(RoundStatistics statistics, boolean newHighscore, Mood mood) {
    return openingFor(statistics.ending(), mood)
        + (newHighscore ? NEW_HIGHSCORE : "")
        + summaryOf(statistics, mood)
        + " Tippe, um das Hauptmenü zu öffnen.";
  }

  static String summaryOf(RoundStatistics statistics, Mood mood) {
    return countedEnemies(statistics.kills(), mood)
        + " in "
        + spokenDuration(statistics.duration())
        + ". "
        + counted(statistics.shotsFired(), "Schuss", "Schüsse")
        + ", "
        + counted(statistics.hits(), "Treffer", "Treffer")
        + ", davon "
        + countedHeadshots(statistics.headshots(), mood)
        + ".";
  }

  private static String openingFor(RoundEnding ending, Mood mood) {
    return switch (ending) {
      case CLEARED -> "Tutorial geschafft. ";
      case PLAYER_KILLED ->
          switch (mood) {
            case SCARY -> "Du bist tot. ";
            case CUTE -> "Du bist verknuddelt. ";
          };
    };
  }

  private static String countedEnemies(Kills kills, Mood mood) {
    List<String> perKind =
        kills.countedKinds().stream().map(kind -> countedKind(kills, kind, mood)).toList();
    if (perKind.isEmpty()) {
      return NO_ENEMIES;
    }
    if (perKind.size() == 1) {
      return perKind.getFirst();
    }
    String allButLast = String.join(", ", perKind.subList(0, perKind.size() - 1));
    return allButLast + " und " + perKind.getLast();
  }

  private static String countedKind(Kills kills, EnemyKind kind, Mood mood) {
    EnemyNames names = EnemyNames.of(kind, mood);
    return counted(kills.countOf(kind), names.singular(), names.plural());
  }

  private static String countedHeadshots(long count, Mood mood) {
    return switch (mood) {
      case SCARY -> counted(count, "Kopfschuss", "Kopfschüsse");
      case CUTE -> counted(count, "Herztreffer", "Herztreffer");
    };
  }

  private static String spokenDuration(Milliseconds duration) {
    long totalSeconds = roundedSecondsOf(duration);
    long minutes = totalSeconds / SECONDS_PER_MINUTE;
    long seconds = totalSeconds % SECONDS_PER_MINUTE;
    if (minutes == 0) {
      return counted(seconds, "Sekunde", "Sekunden");
    }
    String spokenMinutes = counted(minutes, "Minute", "Minuten");
    return seconds == 0 ? spokenMinutes : spokenMinutes + " " + seconds;
  }

  static long roundedSecondsOf(Milliseconds duration) {
    return Math.round((double) duration.value() / MILLIS_PER_SECOND);
  }

  private static String counted(long count, String singular, String plural) {
    return count + " " + (count == 1 ? singular : plural);
  }
}
