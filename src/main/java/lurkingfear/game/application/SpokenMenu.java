package lurkingfear.game.application;

import lurkingfear.game.domain.Announcement;

final class SpokenMenu {

  private static final String TURN_TO_CHOOSE = "Dreh dich, um zu wählen,";

  static final Announcement HOW_TO_CHOOSE =
      Announcement.of(TURN_TO_CHOOSE, "tippe zum Bestätigen.");
  static final Announcement HOW_TO_CHOOSE_AND_REPEAT =
      Announcement.of(TURN_TO_CHOOSE, "tippe zum Bestätigen,", "nach oben wischen wiederholt.");
  static final String NOTHING_SELECTED = "Kein Menüpunkt ausgewählt. Dreh dich zurück nach vorne.";

  private SpokenMenu() {}
}
