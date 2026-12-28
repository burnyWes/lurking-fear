package lurkingfear.game.application;

import java.util.List;
import java.util.Optional;
import lurkingfear.game.domain.Announcement;
import lurkingfear.game.domain.CalendarDate;
import lurkingfear.game.domain.Highscore;
import lurkingfear.game.domain.HighscoreItem;
import lurkingfear.game.domain.Mood;

final class SpokenHighscore {

  static final String TITLE = ShownRecord.HEADING + ".";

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

  static String howToReturn(ControlScheme controls) {
    return controls.either(
        "Dreh dich nach links und tippe, um zurückzukehren.", "Escape kehrt zurück.");
  }

  static Announcement nameOf(HighscoreItem item, Optional<Highscore> highscore, Mood mood) {
    return switch (item) {
      case BACK -> new Announcement(BACK);
      case RECORD -> recordOf(highscore, mood);
    };
  }

  static Announcement describe(
      HighscoreItem item, Optional<Highscore> highscore, Mood mood, ControlScheme controls) {
    return switch (item) {
      case BACK ->
          Announcement.of(
              "Zurück.",
              controls.either(
                  "Tippe, um zum Hauptmenü zurückzukehren.",
                  "Enter oder Escape kehrt zum Hauptmenü zurück."));
      case RECORD -> recordOf(highscore, mood);
    };
  }

  static Announcement recordOf(Optional<Highscore> highscore, Mood mood) {
    return highscore
        .map(best ->
            SpokenStatistics.summaryOf(best.round(), mood)
                .then("Erzielt am " + spokenDate(best.achievedOn()) + "."))
        .orElse(new Announcement(NO_HIGHSCORE));
  }

  private static String spokenDate(CalendarDate date) {
    return date.day() + ". " + MONTHS.get(date.month() - 1) + " " + date.year();
  }
}
