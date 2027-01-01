package lurkingfear.game.application;

import lurkingfear.game.domain.Announcement;
import lurkingfear.game.domain.Combination;
import lurkingfear.game.domain.Mood;
import lurkingfear.game.domain.StoryLevel;

final class SpokenSafe {

  static final String HEADING = "Tresor";
  static final Announcement RESUMED = new Announcement(HEADING + ".");
  private static final String OPENED = "Der Tresor ist offen.";
  private static final String CELLAR_KEY_FOUND =
      "Das ist der Kellerschlüssel! Damit komme ich durch die Hintertür im Keller endlich raus"
          + " aus diesem Gebäude.";

  private static final String INTRODUCTION = "Ein Tresor.";
  private static final String HOW_TO_SET = "Wechsle die Richtung, um eine Zahl festzulegen.";
  private static final String HOW_TO_OPEN = "Bleib auf der dritten Zahl stehen, um ihn zu öffnen.";

  private SpokenSafe() {}

  static Announcement openedIn(PlayedLevel level, Mood mood) {
    if (level instanceof PlayedLevel.Story story && story.level() == StoryLevel.THREE) {
      return Announcement.of(OPENED, cellarKeyIn(mood));
    }
    return Announcement.of(OPENED, "Darin liegt ein Schlüssel.");
  }

  private static String cellarKeyIn(Mood mood) {
    return switch (mood) {
      case SCARY ->
          "Darin liegt ein Schlüssel an einem Anhänger mit einem eingeprägten K. "
              + CELLAR_KEY_FOUND
              + " Jetzt schnell zur Kellertür.";
      case CUTE ->
          "Darin liegt ein Schlüssel an einem Plüschherz mit einem aufgestickten K. "
              + CELLAR_KEY_FOUND
              + " Jetzt schnell zur Kellertür, bevor mich noch jemand verknuddelt.";
    };
  }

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
