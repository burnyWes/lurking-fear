package lurkingfear.game.application;

import lurkingfear.game.domain.PauseMenuItem;

final class SpokenPause {

  static final String TITLE = "Pause.";
  static final String CONTINUED = "Weiter.";

  private SpokenPause() {}

  static String nameOf(PauseMenuItem item) {
    return switch (item) {
      case CONTINUE -> "Weiter";
      case OPTIONS -> "Optionen";
      case MAIN_MENU -> "Hauptmenü";
    };
  }
}
