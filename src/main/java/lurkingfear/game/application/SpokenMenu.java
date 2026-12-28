package lurkingfear.game.application;

import lurkingfear.game.domain.Announcement;

final class SpokenMenu {

  static final String NOTHING_SELECTED = "Kein Menüpunkt ausgewählt. Dreh dich zurück nach vorne.";

  private SpokenMenu() {}

  static String turnToChoose(ControlScheme controls) {
    return controls.either("Dreh dich, um zu wählen,", "Wähle mit Pfeil links und rechts,");
  }

  static String tapToConfirm(ControlScheme controls) {
    return controls.either("tippe zum Bestätigen", "bestätige mit Enter");
  }

  static String swipeUpRepeats(ControlScheme controls) {
    return controls.either("nach oben wischen wiederholt", "I wiederholt");
  }

  static Announcement howToChoose(ControlScheme controls) {
    return Announcement.of(turnToChoose(controls), tapToConfirm(controls) + ".");
  }

  static Announcement howToChooseAndRepeat(ControlScheme controls) {
    return Announcement.of(
        turnToChoose(controls), tapToConfirm(controls) + ",", swipeUpRepeats(controls) + ".");
  }
}
