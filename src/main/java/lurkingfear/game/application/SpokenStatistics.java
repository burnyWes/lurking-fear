package lurkingfear.game.application;

import java.util.ArrayList;
import java.util.List;
import lurkingfear.game.domain.Announcement;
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

  private static final String NEW_HIGHSCORE = "Neuer Highscore!";
  private static final String NO_ENEMIES = "Keine " + EnemyNames.ALL_ENEMIES;

  static Announcement of(
      RoundStatistics statistics,
      boolean newHighscore,
      Mood mood,
      PlayedLevel level,
      ControlScheme controls) {
    Announcement opening = new Announcement(openingFor(statistics.ending(), mood, level));
    Announcement summary =
        level instanceof PlayedLevel.Random random
            ? summaryOf(statistics, mood, zombiesOutOf(statistics.kills(), random, mood))
            : summaryOf(statistics, mood);
    return (newHighscore ? opening.then(NEW_HIGHSCORE) : opening)
        .then(summary)
        .then(closingFor(statistics.ending(), level, controls));
  }

  static Announcement summaryOf(RoundStatistics statistics, Mood mood) {
    return summaryOf(statistics, mood, countedEnemies(statistics.kills(), mood));
  }

  private static Announcement summaryOf(
      RoundStatistics statistics, Mood mood, List<String> countedEnemies) {
    return new Announcement(countedEnemies)
        .then("in " + spokenDuration(statistics.duration()) + ".")
        .then(counted(statistics.shotsFired(), "Schuss", "Schüsse") + ",")
        .then(counted(statistics.hits(), "Treffer", "Treffer") + ",")
        .then("davon " + countedHeadshots(statistics.headshots(), mood) + ".");
  }

  private static String openingFor(RoundEnding ending, Mood mood, PlayedLevel level) {
    return switch (ending) {
      case CLEARED -> "Tutorial geschafft. ";
      case EXIT_REACHED -> exitReachedIn(level);
      case PLAYER_KILLED ->
          switch (mood) {
            case SCARY -> "Du bist tot. ";
            case CUTE -> "Du bist verknuddelt. ";
          };
    };
  }

  private static String exitReachedIn(PlayedLevel level) {
    return switch (level) {
      case PlayedLevel.Story story -> "Level " + story.level().number() + " geschafft. ";
      case PlayedLevel.Random random -> "Fahrstuhl erreicht. ";
      case PlayedLevel.Tutorial tutorial ->
          throw new IllegalArgumentException("the tutorial has no exit");
      case PlayedLevel.Arcade arcade ->
          throw new IllegalArgumentException("the arcade has no exit");
    };
  }

  private static String closingFor(RoundEnding ending, PlayedLevel level, ControlScheme controls) {
    String press = controls.either("Tippe", "Drücke Enter");
    String openMainMenu = press + ", um das Hauptmenü zu öffnen.";
    return switch (level) {
      case PlayedLevel.Random random -> press + ", um zum Zufallsmodus zurückzukehren.";
      case PlayedLevel.Story story ->
          story
              .level()
              .next()
              .filter(next -> ending == RoundEnding.EXIT_REACHED)
              .map(next -> press + ", um Level " + next.number() + " zu starten.")
              .orElse(openMainMenu);
      case PlayedLevel.Tutorial tutorial -> openMainMenu;
      case PlayedLevel.Arcade arcade -> openMainMenu;
    };
  }

  private static List<String> zombiesOutOf(Kills kills, PlayedLevel.Random level, Mood mood) {
    int inAll = level.zombiesInAll();
    EnemyNames names = EnemyNames.of(EnemyKind.ZOMBIE, mood);
    return List.of(
        kills.countOf(EnemyKind.ZOMBIE)
            + " von "
            + inAll
            + " "
            + (inAll == 1 ? names.singular() : names.plural()));
  }

  private static List<String> countedEnemies(Kills kills, Mood mood) {
    List<String> perKind =
        kills.countedKinds().stream().map(kind -> countedKind(kills, kind, mood)).toList();
    if (perKind.isEmpty()) {
      return List.of(NO_ENEMIES);
    }
    if (perKind.size() == 1) {
      return perKind;
    }
    int lastIndex = perKind.size() - 1;
    List<String> listed = new ArrayList<>();
    for (int index = 0; index < lastIndex - 1; index++) {
      listed.add(perKind.get(index) + ",");
    }
    listed.add(perKind.get(lastIndex - 1));
    listed.add("und " + perKind.get(lastIndex));
    return List.copyOf(listed);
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
