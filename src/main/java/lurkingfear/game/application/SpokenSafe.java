package lurkingfear.game.application;

import lurkingfear.game.domain.Announcement;
import lurkingfear.game.domain.Combination;

final class SpokenSafe {

  static final String HEADING = "Tresor";
  static final Announcement RESUMED = new Announcement(HEADING + ".");
  static final Announcement OPENED =
      Announcement.of("Der Tresor ist offen.", "Darin liegt ein Schlüssel.");

  private static final String INTRODUCTION = "Ein Tresor.";
  private static final String HOW_TO_SET = "Wechsle die Richtung, um eine Zahl festzulegen.";
  private static final String HOW_TO_OPEN = "Bleib auf der dritten Zahl stehen, um ihn zu öffnen.";

  private SpokenSafe() {}

  static Announcement introduction(ControlScheme controls) {
    return new Announcement(INTRODUCTION).then(howToCrack(controls));
  }

  static Announcement description(int nextNumber, ControlScheme controls) {
    return Announcement.of(HEADING + ".", "Zahl " + nextNumber + " von " + Combination.LENGTH + ".")
        .then(howToCrack(controls));
  }

  private static Announcement howToCrack(ControlScheme controls) {
    return Announcement.of(
        controls.either("Dreh mit zwei Fingern am Rad.", "Dreh mit Pfeil links und rechts am Rad."),
        HOW_TO_SET,
        HOW_TO_OPEN,
        controls.either("Wische nach unten, um zu gehen.", "Drücke Pfeil runter, um zu gehen."));
  }
}
