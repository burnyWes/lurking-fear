package lurkingfear.game.application;

import lurkingfear.game.domain.Announcement;
import lurkingfear.game.domain.Barrier;
import lurkingfear.game.domain.Inspection;
import lurkingfear.game.domain.Mood;
import lurkingfear.game.domain.StoryLevel;

final class SpokenInspection {

  private SpokenInspection() {}

  static Announcement of(
      StoryLevel level, Inspection inspection, Mood mood, ControlScheme controls) {
    return new Announcement(
        switch (inspection) {
          case Inspection.Window window -> windowIn(level, mood);
          case Inspection.Plain plain -> obstacleIn(level, plain.barrier(), mood);
          case Inspection.Spot spot -> spotIn(level, spot, mood, controls);
        });
  }

  private static String spotIn(
      StoryLevel level, Inspection.Spot spot, Mood mood, ControlScheme controls) {
    return switch (level) {
      case ONE -> levelOneSpot(spot, mood, controls);
      case THREE -> levelThreeSpot(spot, mood, controls);
      case TWO, SAFE_TEST, FIELD_TEST, OBSTACLE_TEST, DOG_TEST -> throw noSpot(level, spot);
    };
  }

  private static String levelOneSpot(Inspection.Spot spot, Mood mood, ControlScheme controls) {
    return switch (spot.letter().symbol()) {
      case 'a' ->
          switch (mood) {
            case SCARY ->
                "Mein Schreibtisch. Die Tastatur mit den fühlbaren Punkten, daneben kalter"
                    + " Kaffee.";
            case CUTE ->
                "Mein Schreibtisch. Die Tastatur mit den fühlbaren Punkten, daneben ein Becher"
                    + " Kakao mit Marshmallows.";
          };
      case 'b' ->
          switch (mood) {
            case SCARY ->
                "Mein Bett. Die Decke ist noch zerwühlt, so schnell bin ich aufgesprungen.";
            case CUTE ->
                "Mein Bett. Die Glitzerdecke ist noch zerwühlt, so schnell bin ich"
                    + " aufgesprungen.";
          };
      case 'c' ->
          switch (mood) {
            case SCARY ->
                spot.emptiedBefore()
                    ? "Mein Schrank. Nur noch Kleidung."
                    : "Mein Schrank. Im obersten Fach liegt die Schachtel mit 30 Pistolenkugeln,"
                        + " die ich für Notfälle aufbewahrt habe.";
            case CUTE ->
                spot.emptiedBefore()
                    ? "Mein Schrank. Nur noch Kuschelpullis."
                    : "Mein Schrank. Im obersten Fach liegt die Dose mit 30 Zauberfunken, die ich"
                        + " für Notfälle aufbewahrt habe.";
          };
      case 'd' ->
          switch (mood) {
            case SCARY -> "Die Küchenzeile. Der Wasserhahn tropft leise.";
            case CUTE -> "Die Küchenzeile. Der Wasserhahn tropft leise im Takt eines Kinderlieds.";
          };
      case 'e' ->
          switch (mood) {
            case SCARY ->
                spot.emptiedBefore()
                    ? "Der Küchenschrank. Nur noch Teller und Tassen."
                    : "Der Küchenschrank. Ganz hinten steht mein Verbandskasten."
                        + useMedikitHint(controls);
            case CUTE ->
                spot.emptiedBefore()
                    ? "Der Küchenschrank. Nur noch bunte Teller und Tassen."
                    : "Der Küchenschrank. Ganz hinten steht mein Pflasterkästchen mit"
                        + " Regenbogenpflastern."
                        + useMedikitHint(controls);
          };
      default -> throw noSpot(StoryLevel.ONE, spot);
    };
  }

  private static String useMedikitHint(ControlScheme controls) {
    return " " + SpokenMedikit.howToUse(controls);
  }

  private static String switchWeaponHint(ControlScheme controls) {
    return controls.either(
        " Mit einem Wisch nach links wechsle ich die Waffe.",
        " Mit der Taste C wechsle ich die Waffe.");
  }

  private static String levelThreeSpot(Inspection.Spot spot, Mood mood, ControlScheme controls) {
    return switch (spot.letter().symbol()) {
      case 'a' ->
          switch (mood) {
            case SCARY ->
                spot.emptiedBefore()
                    ? "Der Schreibtisch des Hausmeisters. Die Halterung darunter ist leer."
                    : "Der Schreibtisch des Hausmeisters. Darunter klemmt eine Schrotflinte."
                        + switchWeaponHint(controls);
            case CUTE ->
                spot.emptiedBefore()
                    ? "Der Schreibtisch des Hausmeisters. Nur noch Glitzerstaub."
                    : "Der Schreibtisch des Hausmeisters. Darunter klemmt eine Glitzerkanone."
                        + switchWeaponHint(controls);
          };
      default -> throw noSpot(StoryLevel.THREE, spot);
    };
  }

  private static IllegalArgumentException noSpot(StoryLevel level, Inspection.Spot spot) {
    return new IllegalArgumentException(level + " has no find spot " + spot.letter().symbol());
  }

  private static String windowIn(StoryLevel level, Mood mood) {
    return switch (level) {
      case ONE ->
          switch (mood) {
            case SCARY -> "Ein Fenster. Der Regen prasselt gegen die Scheibe.";
            case CUTE -> "Ein Fenster. Der Regen trommelt ein fröhliches Lied gegen die Scheibe.";
          };
      case TWO, SAFE_TEST, FIELD_TEST, OBSTACLE_TEST, DOG_TEST ->
          switch (mood) {
            case SCARY -> "Ein Fenster. Es regnet stark.";
            case CUTE -> "Ein Fenster. Es regnet stark, aber irgendwo leuchtet ein Regenbogen.";
          };
      case THREE ->
          switch (mood) {
            case SCARY -> "Ein großes Fenster. Draußen tobt der Regen.";
            case CUTE -> "Ein großes Fenster. Draußen tanzt der Regen.";
          };
    };
  }

  private static String obstacleIn(StoryLevel level, Barrier barrier, Mood mood) {
    return switch (barrier) {
      case SMALL -> smallObstacleIn(level, mood);
      case MEDIUM -> mediumObstacleIn(level, mood);
      case WALL -> throw new IllegalArgumentException("a wall is never inspected");
    };
  }

  private static String smallObstacleIn(StoryLevel level, Mood mood) {
    return switch (level) {
      case ONE ->
          switch (mood) {
            case SCARY -> "Ein Möbelstück.";
            case CUTE -> "Ein Möbelstück mit Glitzeraufklebern.";
          };
      case TWO, SAFE_TEST, FIELD_TEST, OBSTACLE_TEST, DOG_TEST ->
          switch (mood) {
            case SCARY -> "Eine Kiste.";
            case CUTE -> "Eine Kiste voller Luftballons.";
          };
      case THREE ->
          switch (mood) {
            case SCARY -> "Ein Stehtisch voller leerer Gläser.";
            case CUTE -> "Ein Stehtisch voller leerer Kakaotassen.";
          };
    };
  }

  private static String mediumObstacleIn(StoryLevel level, Mood mood) {
    return switch (level) {
      case ONE ->
          switch (mood) {
            case SCARY -> "Ein Schrank.";
            case CUTE -> "Ein Schrank voller Plüschtiere.";
          };
      case TWO, SAFE_TEST, FIELD_TEST, OBSTACLE_TEST, DOG_TEST ->
          switch (mood) {
            case SCARY -> "Ein Regal voller Kartons.";
            case CUTE -> "Ein Regal voller Kuscheltierkartons.";
          };
      case THREE ->
          switch (mood) {
            case SCARY -> "Eine Theke.";
            case CUTE -> "Eine Theke mit Zuckerstreuseln.";
          };
    };
  }
}
