package lurkingfear.game.application;

import lurkingfear.game.domain.Announcement;
import lurkingfear.game.domain.PauseMenuItem;

final class SpokenPause {

  static final String HEADING = "Pause";
  static final String TITLE = HEADING + ".";
  static final String CONTINUED = "Weiter.";
  static final Announcement HOW_TO_CHOOSE_REPEAT_AND_DESCRIBE =
      Announcement.of(
          SpokenMenu.TURN_TO_CHOOSE,
          "tippe zum Bestätigen,",
          "nach oben wischen wiederholt,",
          SpokenPause.HOW_TO_DESCRIBE);
  static final Announcement HOW_TO_CHOOSE_AND_DESCRIBE =
      Announcement.of(
          SpokenMenu.TURN_TO_CHOOSE, "tippe zum Bestätigen,", SpokenPause.HOW_TO_DESCRIBE);

  private static final String HOW_TO_DESCRIBE = "mit zwei Fingern tippen beschreibt die Umgebung.";

  private SpokenPause() {}

  static String nameOf(PauseMenuItem item) {
    return switch (item) {
      case CONTINUE -> "Weiter";
      case OPTIONS -> "Optionen";
      case MAIN_MENU -> "Hauptmenü";
    };
  }
}
