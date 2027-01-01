package lurkingfear.game.application;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import lurkingfear.game.domain.CalendarDate;
import lurkingfear.game.domain.EnemyKind;
import lurkingfear.game.domain.Highscore;
import lurkingfear.game.domain.Kills;
import lurkingfear.game.domain.Milliseconds;
import lurkingfear.game.domain.Mood;
import lurkingfear.game.domain.RandomRanking;
import lurkingfear.game.domain.Rank;
import lurkingfear.game.domain.RecordRow;
import lurkingfear.game.domain.RoundStatistics;
import lurkingfear.game.domain.Share;

final class ShownRecord {

  static final String HEADING = "Highscore";
  static final String NO_RECORD = "Noch kein Highscore.";

  private static final String RANK = "Rang";
  private static final String TIME = "Zeit";
  private static final String EXPLORATION = "Erkundung";
  private static final String DURATION = "Dauer";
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
      List<RecordRow> enemies = new ArrayList<>();
      enemies.add(
          new RecordRow(
              EnemyNames.of(EnemyKind.ZOMBIE, mood).plural(), zombiesOutOfAll(round, random)));
      if (random.dogsInAll() > 0) {
        enemies.add(
            new RecordRow(
                EnemyNames.of(EnemyKind.DOG, mood).plural(), dogsOutOfAll(round, random)));
      }
      return rowsOf(round, mood, enemies);
    }
    return rowsOf(round, mood);
  }

  static List<RecordRow> rowsOf(
      RoundStatistics round, Mood mood, PlayedLevel level, Optional<RandomRanking> ranking) {
    if (level instanceof PlayedLevel.Random random && ranking.isPresent()) {
      return rankedRowsOf(round, mood, random, ranking.get());
    }
    return rowsOf(round, mood, level);
  }

  static List<RecordRow> rowsOf(
      RoundStatistics round,
      Mood mood,
      PlayedLevel level,
      Optional<RandomRanking> ranking,
      Optional<Share> exploration) {
    List<RecordRow> rows = rowsOf(round, mood, level, ranking);
    return exploration.map(shown -> withExploration(rows, shown)).orElse(rows);
  }

  private static List<RecordRow> withExploration(List<RecordRow> rows, Share exploration) {
    List<RecordRow> explored = new ArrayList<>(rows);
    int belowTheDuration = rows.indexOf(rowLabelled(rows, DURATION)) + 1;
    explored.add(belowTheDuration, new RecordRow(EXPLORATION, percentOf(exploration)));
    return List.copyOf(explored);
  }

  private static RecordRow rowLabelled(List<RecordRow> rows, String label) {
    return rows.stream().filter(row -> row.label().equals(label)).findFirst().orElseThrow();
  }

  private static String percentOf(Share share) {
    return share.wholePercent() + " %";
  }

  static Optional<RecordRow> highlightOf(Optional<RandomRanking> ranking) {
    return ranking.map(shown -> new RecordRow(RANK, shown.overall().letter()));
  }

  private static List<RecordRow> rankedRowsOf(
      RoundStatistics round, Mood mood, PlayedLevel.Random level, RandomRanking ranking) {
    String zombiesOutOfAll = zombiesOutOfAll(round, level);
    List<RecordRow> rows = new ArrayList<>();
    rows.add(new RecordRow(TIME, ranked(ranking.timeRank(), durationOf(round.duration()))));
    rows.add(
        new RecordRow(
            EXPLORATION, ranked(ranking.explorationRank(), percentOf(ranking.exploration()))));
    rows.add(
        new RecordRow(
            EnemyNames.of(EnemyKind.ZOMBIE, mood).plural(),
            ranking
                .zombieRank()
                .map(rank -> ranked(rank, zombiesOutOfAll))
                .orElse(zombiesOutOfAll)));
    if (level.dogsInAll() > 0) {
      String dogsOutOfAll = dogsOutOfAll(round, level);
      rows.add(
          new RecordRow(
              EnemyNames.of(EnemyKind.DOG, mood).plural(),
              ranking.dogRank().map(rank -> ranked(rank, dogsOutOfAll)).orElse(dogsOutOfAll)));
    }
    rows.addAll(shotRowsOf(round, mood));
    return List.copyOf(rows);
  }

  private static String ranked(Rank rank, String figure) {
    return rank.letter() + ", " + figure;
  }

  private static String zombiesOutOfAll(RoundStatistics round, PlayedLevel.Random level) {
    return round.kills().countOf(EnemyKind.ZOMBIE) + " von " + level.zombiesInAll();
  }

  private static String dogsOutOfAll(RoundStatistics round, PlayedLevel.Random level) {
    return round.kills().countOf(EnemyKind.DOG) + " von " + level.dogsInAll();
  }

  private static List<RecordRow> rowsOf(RoundStatistics round, Mood mood, List<RecordRow> kills) {
    List<RecordRow> rows = new ArrayList<>(kills);
    rows.add(new RecordRow(DURATION, durationOf(round.duration())));
    rows.addAll(shotRowsOf(round, mood));
    return List.copyOf(rows);
  }

  private static List<RecordRow> shotRowsOf(RoundStatistics round, Mood mood) {
    return List.of(
        new RecordRow("Schüsse", String.valueOf(round.shotsFired())),
        new RecordRow("Treffer", String.valueOf(round.hits())),
        new RecordRow(headshotsOf(mood), String.valueOf(round.headshots())));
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
