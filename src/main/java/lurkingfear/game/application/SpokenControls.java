package lurkingfear.game.application;

import java.util.List;

final class SpokenControls {

  static final List<String> GESTURES =
      List.of(
          "Nach unten wischen schießt,",
          "nach rechts wischen lädt nach,",
          "nach links wischen wechselt die Waffe,",
          "nach oben wischen sagt den Status an,",
          "mit zwei Fingern tippen pausiert.");
  static final String WALKING =
      "Halte den oberen Rand gedrückt, um vorwärts zu laufen, den unteren Rand, um rückwärts zu"
          + " gehen.";

  private SpokenControls() {}
}
