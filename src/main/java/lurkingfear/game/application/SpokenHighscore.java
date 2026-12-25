package lurkingfear.game.application;

import java.util.List;
import java.util.Optional;
import lurkingfear.game.domain.CalendarDate;
import lurkingfear.game.domain.Highscore;
import lurkingfear.game.domain.HighscoreItem;
import lurkingfear.game.domain.Mood;

final class SpokenHighscore {

  static final String TITLE = ShownRecord.HEADING + ".";
  static final String HOW_TO_RETURN = "Dreh dich nach links und tippe, um zurückzukehren.";

  private static final String NO_HIGHSCORE =
      "Noch kein Highscore. Spiele den Arcade-Modus, um einen aufzustellen.";
  private static final List<String> MONTHS =
      List.of(
          "Januar",
          "Februar",
          "März",
          "April",
          "Mai",
          "Juni",
          "Juli",
          "August",
          "September",
          "Oktober",
          "November",
          "Dezember");

  static final String BACK = "Zurück";

  private SpokenHighscore() {}

  static String nameOf(HighscoreItem item, Optional<Highscore> highscore, Mood mood) {
    return switch (item) {
      case BACK -> BACK;
      case RECORD -> recordOf(highscore, mood);
    };
  }

  static String describe(HighscoreItem item, Optional<Highscore> highscore, Mood mood) {
    return switch (item) {
      case BACK -> "Zurück. Tippe, um zum Hauptmenü zurückzukehren.";
      case RECORD -> recordOf(highscore, mood);
    };
  }

  static String recordOf(Optional<Highscore> highscore, Mood mood) {
    return highscore
        .map(best ->
            SpokenStatistics.summaryOf(best.round(), mood)
                + " Erzielt am "
                + spokenDate(best.achievedOn())
                + ".")
        .orElse(NO_HIGHSCORE);
  }

  private static String spokenDate(CalendarDate date) {
    return date.day() + ". " + MONTHS.get(date.month() - 1) + " " + date.year();
  }
}
