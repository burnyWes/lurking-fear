package lurkingfear.game.application;

import lurkingfear.game.domain.Announcement;
import lurkingfear.game.domain.FieldNumber;
import lurkingfear.game.domain.Mood;
import lurkingfear.game.domain.StoryLevel;

final class SpokenFields {

  static final Announcement NO_HINT_YET = new Announcement("Noch kein Hinweis.");

  private SpokenFields() {}

  static Announcement of(StoryLevel level, FieldNumber field, Mood mood) {
    return switch (level) {
      case FIELD_TEST -> new Announcement(fieldTest(field.value(), mood));
      case ONE, TWO, SAFE_TEST, OBSTACLE_TEST, DOG_TEST ->
          throw new IllegalArgumentException(level + " has no field " + field.value());
    };
  }

  private static String fieldTest(int field, Mood mood) {
    return switch (field) {
      case 1 ->
          switch (mood) {
            case SCARY ->
                "Der Boden unter mir knarzt. Irgendwo weiter vorn muss der Weg hinausführen."
                    + " Ich folge dem Piepen.";
            case CUTE ->
                "Unter meinen Füßen knistert Glitzer. Irgendwo weiter vorn muss der Weg"
                    + " hinausführen. Ich folge dem Piepen.";
          };
      case 2 ->
          switch (mood) {
            case SCARY ->
                "Hier zieht es eiskalt durch eine Ritze. Ich sollte nicht stehen bleiben.";
            case CUTE -> "Hier duftet es nach Zuckerwatte. Ich sollte nicht stehen bleiben.";
          };
      case 3 ->
          switch (mood) {
            case SCARY -> "Diese Tür ist verschlossen. Ich muss zum Fahrstuhl am Ende des Gangs.";
            case CUTE ->
                "Diese Tür ist mit Regenbogenband zugeklebt. Ich muss zum Fahrstuhl am Ende"
                    + " des Gangs.";
          };
      default -> throw new IllegalArgumentException("the field test has no field " + field);
    };
  }
}
