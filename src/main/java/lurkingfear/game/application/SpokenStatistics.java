package lurkingfear.game.application;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import lurkingfear.game.domain.Announcement;
import lurkingfear.game.domain.EnemyKind;
import lurkingfear.game.domain.Kills;
import lurkingfear.game.domain.Milliseconds;
import lurkingfear.game.domain.Mood;
import lurkingfear.game.domain.RoundEnding;
import lurkingfear.game.domain.RoundStatistics;
import lurkingfear.game.domain.StoryLevel;

final class SpokenStatistics {

  private static final long MILLIS_PER_SECOND = 1000;
  private static final long SECONDS_PER_MINUTE = 60;

  private SpokenStatistics() {}

  private static final String NEW_HIGHSCORE = "Neuer Highscore!";
  private static final String HOW_TO_OPEN_MAIN_MENU = "Tippe, um das Hauptmenü zu öffnen.";
  private static final String NO_ENEMIES = "Keine " + EnemyNames.ALL_ENEMIES;

  static Announcement of(
      RoundStatistics statistics,
      boolean newHighscore,
      Mood mood,
      Optional<StoryLevel> storyLevel) {
    Announcement opening = new Announcement(openingFor(statistics.ending(), mood, storyLevel));
    return (newHighscore ? opening.then(NEW_HIGHSCORE) : opening)
        .then(summaryOf(statistics, mood))
        .then(closingFor(statistics.ending(), storyLevel));
  }

  static Announcement summaryOf(RoundStatistics statistics, Mood mood) {
    return new Announcement(countedEnemies(statistics.kills(), mood))
        .then("in " + spokenDuration(statistics.duration()) + ".")
        .then(counted(statistics.shotsFired(), "Schuss", "Schüsse") + ",")
        .then(counted(statistics.hits(), "Treffer", "Treffer") + ",")
        .then("davon " + countedHeadshots(statistics.headshots(), mood) + ".");
  }

  private static String openingFor(RoundEnding ending, Mood mood, Optional<StoryLevel> storyLevel) {
    return switch (ending) {
      case CLEARED -> "Tutorial geschafft. ";
      case EXIT_REACHED -> "Level " + numberOf(storyLevel) + " geschafft. ";
      case PLAYER_KILLED ->
          switch (mood) {
            case SCARY -> "Du bist tot. ";
            case CUTE -> "Du bist verknuddelt. ";
          };
    };
  }

  private static String closingFor(RoundEnding ending, Optional<StoryLevel> storyLevel) {
    Optional<StoryLevel> nextLevel =
        storyLevel.filter(level -> ending == RoundEnding.EXIT_REACHED).flatMap(StoryLevel::next);
    return nextLevel
        .map(level -> "Tippe, um Level " + level.number() + " zu starten.")
        .orElse(HOW_TO_OPEN_MAIN_MENU);
  }

  private static int numberOf(Optional<StoryLevel> storyLevel) {
    return storyLevel
        .orElseThrow(() -> new IllegalArgumentException("an exit lies only in a story level"))
        .number();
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
