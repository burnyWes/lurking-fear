package lurkingfear.game.application;

import lurkingfear.game.domain.Milliseconds;
import lurkingfear.game.domain.RoundEnding;
import lurkingfear.game.domain.RoundStatistics;

final class SpokenStatistics {

  private static final long MILLIS_PER_SECOND = 1000;
  private static final long SECONDS_PER_MINUTE = 60;

  private SpokenStatistics() {}

  private static final String NEW_HIGHSCORE = "Neuer Highscore! ";

  static String of(RoundStatistics statistics, boolean newHighscore) {
    return openingFor(statistics.ending())
        + (newHighscore ? NEW_HIGHSCORE : "")
        + summaryOf(statistics)
        + " Tippe, um das Hauptmenü zu öffnen.";
  }

  static String summaryOf(RoundStatistics statistics) {
    return counted(statistics.zombiesKilled(), "Zombie", "Zombies")
        + " in "
        + spokenDuration(statistics.duration())
        + ". "
        + counted(statistics.shotsFired(), "Schuss", "Schüsse")
        + ", "
        + counted(statistics.hits(), "Treffer", "Treffer")
        + ", davon "
        + counted(statistics.headshots(), "Kopfschuss", "Kopfschüsse")
        + ".";
  }

  private static String openingFor(RoundEnding ending) {
    return switch (ending) {
      case CLEARED -> "Tutorial geschafft. ";
      case PLAYER_KILLED -> "Du bist tot. ";
    };
  }

  private static String spokenDuration(Milliseconds duration) {
    long totalSeconds = Math.round((double) duration.value() / MILLIS_PER_SECOND);
    long minutes = totalSeconds / SECONDS_PER_MINUTE;
    long seconds = totalSeconds % SECONDS_PER_MINUTE;
    if (minutes == 0) {
      return counted(seconds, "Sekunde", "Sekunden");
    }
    String spokenMinutes = counted(minutes, "Minute", "Minuten");
    return seconds == 0 ? spokenMinutes : spokenMinutes + " " + seconds;
  }

  private static String counted(long count, String singular, String plural) {
    return count + " " + (count == 1 ? singular : plural);
  }
}
