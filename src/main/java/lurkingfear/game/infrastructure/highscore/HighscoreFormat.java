package lurkingfear.game.infrastructure.highscore;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import lurkingfear.game.domain.CalendarDate;
import lurkingfear.game.domain.EnemyKind;
import lurkingfear.game.domain.Highscore;
import lurkingfear.game.domain.Kills;
import lurkingfear.game.domain.Milliseconds;
import lurkingfear.game.domain.RoundEnding;
import lurkingfear.game.domain.RoundStatistics;

final class HighscoreFormat {

  private static final String ENDING = "ending";
  private static final String ZOMBIES = "zombies";
  private static final String DOGS = "dogs";
  private static final String DURATION = "duration";
  private static final String SHOTS = "shots";
  private static final String HITS = "hits";
  private static final String HEADSHOTS = "headshots";
  private static final String DATE = "date";

  private HighscoreFormat() {}

  static String write(Highscore highscore) {
    RoundStatistics round = highscore.round();
    return field(ENDING, round.ending().name())
        + ";"
        + field(ZOMBIES, round.kills().countOf(EnemyKind.ZOMBIE))
        + ";"
        + field(DOGS, round.kills().countOf(EnemyKind.DOG))
        + ";"
        + field(DURATION, round.duration().value())
        + ";"
        + field(SHOTS, round.shotsFired())
        + ";"
        + field(HITS, round.hits())
        + ";"
        + field(HEADSHOTS, round.headshots())
        + ";"
        + field(DATE, write(highscore.achievedOn()));
  }

  static Optional<Highscore> read(String text) {
    try {
      Map<String, String> fields = fieldsOf(text);
      return Optional.of(new Highscore(roundOf(fields), dateOf(fieldOf(fields, DATE))));
    } catch (IllegalArgumentException invalid) {
      return Optional.empty();
    }
  }

  private static RoundStatistics roundOf(Map<String, String> fields) {
    return new RoundStatistics(
        RoundEnding.valueOf(fieldOf(fields, ENDING)),
        killsOf(fields),
        new Milliseconds(Long.parseLong(fieldOf(fields, DURATION))),
        countOf(fields, SHOTS),
        countOf(fields, HITS),
        countOf(fields, HEADSHOTS));
  }

  private static Kills killsOf(Map<String, String> fields) {
    Kills zombies = Kills.none().plus(EnemyKind.ZOMBIE, countOf(fields, ZOMBIES));
    if (!fields.containsKey(DOGS)) {
      return zombies;
    }
    return zombies.plus(EnemyKind.DOG, countOf(fields, DOGS));
  }

  private static String write(CalendarDate date) {
    return date.year() + "-" + twoDigits(date.month()) + "-" + twoDigits(date.day());
  }

  private static String twoDigits(int number) {
    return number < 10 ? "0" + number : String.valueOf(number);
  }

  private static CalendarDate dateOf(String text) {
    String[] yearMonthDay = text.split("-", -1);
    if (yearMonthDay.length != 3) {
      throw new IllegalArgumentException("not a date: " + text);
    }
    return new CalendarDate(
        Integer.parseInt(yearMonthDay[2]),
        Integer.parseInt(yearMonthDay[1]),
        Integer.parseInt(yearMonthDay[0]));
  }

  private static int countOf(Map<String, String> fields, String key) {
    int count = Integer.parseInt(fieldOf(fields, key));
    if (count < 0) {
      throw new IllegalArgumentException("negative count: " + key);
    }
    return count;
  }

  private static String field(String key, Object value) {
    return key + "=" + value;
  }

  private static Map<String, String> fieldsOf(String text) {
    Map<String, String> fields = new HashMap<>();
    for (String field : text.split(";")) {
      String[] keyAndValue = field.split("=", -1);
      if (keyAndValue.length != 2) {
        throw new IllegalArgumentException("not a field: " + field);
      }
      fields.put(keyAndValue[0], keyAndValue[1]);
    }
    return fields;
  }

  private static String fieldOf(Map<String, String> fields, String key) {
    String value = fields.get(key);
    if (value == null) {
      throw new IllegalArgumentException("missing field: " + key);
    }
    return value;
  }
}
