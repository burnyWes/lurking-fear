package lurkingfear.game.application;

import java.util.List;
import java.util.stream.Collectors;
import lurkingfear.game.domain.Announcement;
import lurkingfear.game.domain.PasswordStroke;
import lurkingfear.game.domain.StoryMenuItem;
import lurkingfear.game.domain.StoryPassword;

final class SpokenStory {

  static final String TITLE = "Storymodus";
  static final String PASSWORD_TITLE = "Passwort eingeben";
  static final String WRONG_PASSWORD = "Falsches Passwort.";

  private static final String PASSWORD = "Passwort: ";
  private static final String ENTERED = "Eingegeben: ";
  private static final String NOTHING_ENTERED = "Noch nichts eingegeben.";

  private SpokenStory() {}

  static String nameOf(StoryMenuItem item) {
    return switch (item) {
      case BACK -> "Zurück";
      case LOAD -> "Spiel laden";
      case NEW_GAME -> "Neues Spiel";
    };
  }

  static Announcement howToChoose(ControlScheme controls) {
    return SpokenMenu.howToChoose(controls);
  }

  static String howToEnterThePassword(ControlScheme controls) {
    return controls.either(
        "Wische vier Richtungen. Tippe, um abzubrechen.",
        "Drücke vier Pfeiltasten. Escape bricht ab.");
  }

  static String nameOf(PasswordStroke stroke) {
    return switch (stroke) {
      case UP -> "oben";
      case DOWN -> "unten";
      case LEFT -> "links";
      case RIGHT -> "rechts";
    };
  }

  static String passwordOf(StoryPassword password) {
    return PASSWORD + directionsOf(password.strokes()) + ".";
  }

  static String enteredOf(List<PasswordStroke> strokes) {
    return strokes.isEmpty() ? NOTHING_ENTERED : ENTERED + directionsOf(strokes) + ".";
  }

  private static String directionsOf(List<PasswordStroke> strokes) {
    return strokes.stream().map(SpokenStory::nameOf).collect(Collectors.joining(", "));
  }

  static String shownPasswordOf(StoryPassword password) {
    return PASSWORD + password.shown();
  }
}
