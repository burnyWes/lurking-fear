package lurkingfear.game.application;

import lurkingfear.game.domain.EnemyKind;
import lurkingfear.game.domain.Mood;

record EnemyNames(String singular, String plural, String dativePlural) {

  static final String ALL_ENEMIES = "Gegner";

  static EnemyNames of(EnemyKind kind, Mood mood) {
    return switch (mood) {
      case SCARY ->
          switch (kind) {
            case ZOMBIE -> new EnemyNames("Zombie", "Zombies", "Zombies");
            case DOG -> new EnemyNames("Hund", "Hunde", "Hunden");
          };
      case CUTE ->
          switch (kind) {
            case ZOMBIE -> new EnemyNames("Einhorn", "Einhörner", "Einhörner");
            case DOG -> new EnemyNames("Welpe", "Welpen", "Welpen");
          };
    };
  }
}
