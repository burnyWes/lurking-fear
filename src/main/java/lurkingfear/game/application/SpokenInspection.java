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
          case Inspection.Window window -> windowIn(level, mood, window.broken());
          case Inspection.Plain plain -> obstacleIn(level, plain.barrier(), mood);
          case Inspection.Spot spot -> spotIn(level, spot, mood, controls);
        });
  }

  private static String spotIn(
      StoryLevel level, Inspection.Spot spot, Mood mood, ControlScheme controls) {
    return switch (level) {
      case ONE -> levelOneSpot(spot, mood, controls);
      case TWO -> levelTwoSpot(spot, mood);
      case THREE -> levelThreeSpot(spot, mood, controls);
      case SAFE_TEST, FIELD_TEST, OBSTACLE_TEST, DOG_TEST -> throw noSpot(level, spot);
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

  private static String levelTwoSpot(Inspection.Spot spot, Mood mood) {
    return switch (spot.letter().symbol()) {
      case 'a' ->
          switch (mood) {
            case SCARY ->
                foundOrEmptied(
                    spot,
                    "Ein Rollcontainer. In der obersten Schublade liegt eine Schachtel mit 30"
                        + " Pistolenkugeln.",
                    "Ein Rollcontainer. Die Schubladen sind leer.");
            case CUTE ->
                foundOrEmptied(
                    spot,
                    "Ein Rollcontainer. In der obersten Schublade liegt eine Dose mit 30"
                        + " Zauberfunken.",
                    "Ein Rollcontainer. Nur noch Radiergummis mit Erdbeerduft.");
          };
      case 'b' ->
          switch (mood) {
            case SCARY ->
                foundOrEmptied(
                    spot,
                    "Ein verstaubter Aktenschrank. Zwischen den Ordnern steckt eine Schachtel mit"
                        + " 30 Pistolenkugeln.",
                    "Ein verstaubter Aktenschrank. Nur noch vergilbte Ordner.");
            case CUTE ->
                foundOrEmptied(
                    spot,
                    "Ein verstaubter Aktenschrank. Zwischen den Ordnern steckt eine Dose mit 30"
                        + " Zauberfunken.",
                    "Ein verstaubter Aktenschrank. Nur noch Ordner mit Einhornaufklebern.");
          };
      case 'c' ->
          switch (mood) {
            case SCARY ->
                foundOrEmptied(
                    spot,
                    "Ein Tisch. Darauf steht ein Verbandskasten.",
                    "Ein Tisch. Nur noch Staub.");
            case CUTE ->
                foundOrEmptied(
                    spot,
                    "Ein Tisch. Darauf steht ein Pflasterkästchen mit Regenbogenpflastern.",
                    "Ein Tisch. Nur noch ein paar Glitzerkrümel.");
          };
      case 'd' ->
          switch (mood) {
            case SCARY ->
                "Verstaubte Aktenschränke. Die Schubladen stehen offen, überall liegen Papiere"
                    + " herum.";
            case CUTE ->
                "Verstaubte Aktenschränke. Die Schubladen stehen offen, überall liegen bunte"
                    + " Malblätter herum.";
          };
      default -> throw noSpot(StoryLevel.TWO, spot);
    };
  }

  private static String foundOrEmptied(Inspection.Spot spot, String found, String emptied) {
    return spot.emptiedBefore() ? emptied : found;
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
      case 'b' ->
          switch (mood) {
            case SCARY ->
                foundOrEmptied(
                    spot,
                    "Ein Kaffeetisch. Zwischen leeren Gläsern liegen 6 Schrotpatronen.",
                    "Ein Kaffeetisch. Nur noch leere Gläser.");
            case CUTE ->
                foundOrEmptied(
                    spot,
                    "Ein Kaffeetisch. Zwischen leeren Kakaotassen liegen 6 Glitzerpatronen.",
                    "Ein Kaffeetisch. Nur noch leere Kakaotassen.");
          };
      case 'c' ->
          switch (mood) {
            case SCARY ->
                "Der Haupteingang. Davor türmt sich Gerümpel: Stühle, Tische, ein umgekippter"
                    + " Getränkeautomat. Hier komme ich nicht durch.";
            case CUTE ->
                "Der Haupteingang. Davor türmen sich Kuscheltiere, Sitzsäcke und ein umgekippter"
                    + " Bonbonautomat. Hier komme ich nicht durch.";
          };
      case 'd' ->
          switch (mood) {
            case SCARY ->
                foundOrEmptied(
                    spot,
                    "Ein gut sortierter Aktenschrank. Im Fach Erste Hilfe steht ein"
                        + " Verbandskasten.",
                    "Ein gut sortierter Aktenschrank. Nur noch ordentlich beschriftete Ordner.");
            case CUTE ->
                foundOrEmptied(
                    spot,
                    "Ein gut sortierter Aktenschrank. Im Fach Erste Hilfe steht ein"
                        + " Pflasterkästchen mit Regenbogenpflastern.",
                    "Ein gut sortierter Aktenschrank. Nur noch Ordner mit Glitzerrücken.");
          };
      case 'e' ->
          switch (mood) {
            case SCARY ->
                foundOrEmptied(
                    spot,
                    "Die Theke. Dahinter liegt eine Schachtel mit 30 Pistolenkugeln, die der"
                        + " Wachdienst vergessen hat.",
                    "Die Theke. Dahinter nur noch Scherben.");
            case CUTE ->
                foundOrEmptied(
                    spot,
                    "Die Theke. Dahinter liegt eine Dose mit 30 Zauberfunken.",
                    "Die Theke. Dahinter nur noch Zuckerstreusel.");
          };
      default -> throw noSpot(StoryLevel.THREE, spot);
    };
  }

  private static IllegalArgumentException noSpot(StoryLevel level, Inspection.Spot spot) {
    return new IllegalArgumentException(level + " has no find spot " + spot.letter().symbol());
  }

  private static String windowIn(StoryLevel level, Mood mood, boolean broken) {
    return broken ? brokenWindowIn(level, mood) : windowIn(level, mood);
  }

  private static String brokenWindowIn(StoryLevel level, Mood mood) {
    return switch (level) {
      case THREE ->
          switch (mood) {
            case SCARY ->
                "Ein zerborstenes Fenster. Regen und Wind peitschen herein, am Boden knirschen"
                    + " Scherben. Hier ist der Hund durchgekommen.";
            case CUTE ->
                "Ein offenes Fenster. Der Regen hüpft herein und lässt die Glitzerscherben"
                    + " funkeln. Hier ist das Hündchen hereingehüpft.";
          };
      case DOG_TEST ->
          switch (mood) {
            case SCARY -> "Ein zerbrochenes Fenster. Der Regen prasselt herein.";
            case CUTE -> "Ein offenes Fenster. Der Regen tanzt herein.";
          };
      case ONE, TWO, SAFE_TEST, FIELD_TEST, OBSTACLE_TEST ->
          throw new IllegalArgumentException(level + " has no broken window");
    };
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
