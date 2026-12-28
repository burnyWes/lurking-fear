package lurkingfear.game.application;

import java.util.List;

final class SpokenControls {

  private static final List<String> GESTURES =
      List.of(
          "Nach unten wischen schießt,",
          "nach rechts wischen lädt nach,",
          "nach links wischen wechselt die Waffe,",
          "nach oben wischen sagt den Status an,",
          "mit zwei Fingern tippen pausiert.");
  private static final List<String> KEYS =
      List.of(
          "Leertaste schießt,",
          "R lädt nach,",
          "C wechselt die Waffe,",
          "I sagt den Status an,",
          "Escape pausiert.");
  private static final List<String> WALKING_BY_TOUCH =
      List.of(
          "Halte den oberen Rand gedrückt, um vorwärts zu laufen, den unteren Rand, um rückwärts"
              + " zu gehen.");
  private static final List<String> WALKING_BY_KEYS =
      List.of(
          "Pfeil links und rechts drehen dich, mit Umschalt schneller.",
          "Pfeil hoch läuft vorwärts, Pfeil runter rückwärts.");

  private SpokenControls() {}

  static List<String> fighting(ControlScheme controls) {
    return controls.either(GESTURES, KEYS);
  }

  static List<String> walking(ControlScheme controls) {
    return controls.either(WALKING_BY_TOUCH, WALKING_BY_KEYS);
  }
}
