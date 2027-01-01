package lurkingfear.game.application;

import lurkingfear.game.domain.Announcement;
import lurkingfear.game.domain.PauseMenuItem;

final class SpokenPause {

  static final String HEADING = "Pause";
  static final String TITLE = HEADING + ".";
  static final String CONTINUED = "Weiter.";

  private static final String HOW_TO_DESCRIBE_BY_TOUCH =
      "mit zwei Fingern tippen beschreibt die Umgebung.";
  private static final String HOW_TO_CONTINUE_BY_KEYS = "Escape spielt weiter.";
  private static final String HOW_TO_EXPLORE_THE_MAP_BY_KEYS =
      "W, A, S und D verschieben die Karte, Pfeil hoch und runter zoomen, U sagt die Umgebung"
          + " an.";

  private SpokenPause() {}

  static Announcement howToChooseAndRepeat(ControlScheme controls, boolean withMap) {
    return switch (controls) {
      case TOUCH ->
          withMap
              ? Announcement.of(
                  SpokenMenu.turnToChoose(controls),
                  SpokenMenu.tapToConfirm(controls) + ",",
                  SpokenMenu.swipeUpRepeats(controls) + ",",
                  HOW_TO_DESCRIBE_BY_TOUCH)
              : SpokenMenu.howToChooseAndRepeat(controls);
      case KEYBOARD -> SpokenMenu.howToChooseAndRepeat(controls).then(keyboardExtras(withMap));
    };
  }

  static Announcement howToChoose(ControlScheme controls, boolean withMap) {
    return switch (controls) {
      case TOUCH ->
          withMap
              ? Announcement.of(
                  SpokenMenu.turnToChoose(controls),
                  SpokenMenu.tapToConfirm(controls) + ",",
                  HOW_TO_DESCRIBE_BY_TOUCH)
              : SpokenMenu.howToChoose(controls);
      case KEYBOARD -> SpokenMenu.howToChoose(controls).then(keyboardExtras(withMap));
    };
  }

  private static Announcement keyboardExtras(boolean withMap) {
    Announcement continuing = new Announcement(HOW_TO_CONTINUE_BY_KEYS);
    return withMap ? continuing.then(HOW_TO_EXPLORE_THE_MAP_BY_KEYS) : continuing;
  }

  static Announcement findAreas(int count) {
    return new Announcement(
        switch (count) {
          case 0 -> "Hier liegt nichts mehr.";
          case 1 -> "In einem Bereich liegt noch etwas.";
          default -> "In " + count + " Bereichen liegt noch etwas.";
        });
  }

  static Announcement howToRepeatTheHint(ControlScheme controls) {
    return new Announcement(
        controls.either(
            "Wische nach unten für den letzten Hinweis.", "H wiederholt den letzten Hinweis."));
  }

  static String nameOf(PauseMenuItem item) {
    return switch (item) {
      case CONTINUE -> "Weiter";
      case OPTIONS -> "Optionen";
      case MAIN_MENU -> "Hauptmenü";
    };
  }
}
