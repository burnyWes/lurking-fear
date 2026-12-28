package lurkingfear.game.application;

import java.util.Optional;
import lurkingfear.game.domain.Announcement;
import lurkingfear.game.domain.ResultMenuItem;

final class SpokenResult {

  private SpokenResult() {}

  static String nameOf(ResultMenuItem item) {
    return switch (item) {
      case RETRY -> "Erneut versuchen";
      case RANDOM_MENU -> "Zufallsmodus";
      case MAIN_MENU -> "Hauptmenü";
    };
  }

  static Announcement onOpening(Announcement statistics, ControlScheme controls) {
    return statistics
        .then(SpokenMenu.howToChooseAndRepeat(controls))
        .then(nameOf(ResultMenuItem.RETRY) + ".");
  }

  static Announcement onRepeating(
      Announcement statistics, Optional<ResultMenuItem> selected, ControlScheme controls) {
    return statistics.then(
        selected
            .map(
                item -> new Announcement(nameOf(item) + ".").then(SpokenMenu.howToChoose(controls)))
            .orElse(new Announcement(SpokenMenu.NOTHING_SELECTED)));
  }
}
