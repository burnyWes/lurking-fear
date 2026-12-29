package lurkingfear.game.application;

import java.util.Optional;
import lurkingfear.game.domain.Announcement;
import lurkingfear.game.domain.Button;
import lurkingfear.game.domain.EnemyCount;
import lurkingfear.game.domain.EnemyKind;
import lurkingfear.game.domain.LevelSize;
import lurkingfear.game.domain.Mood;
import lurkingfear.game.domain.RandomMenuItem;
import lurkingfear.game.domain.RandomSetup;

final class SpokenRandomSetup {

  static final String TITLE = "Zufallsmodus";

  private static final String ROLLED = "Zufällig";
  private static final String ROLLED_MANY = "zufällig viele";
  private static final EnemyCount NONE = new EnemyCount.Exact(0);

  private SpokenRandomSetup() {}

  static String howToChange(ControlScheme controls) {
    return controls.either(
        "Wische nach rechts oder links, um zu ändern.", "Pfeil hoch oder runter ändert den Wert.");
  }

  static Announcement howToUse(ControlScheme controls) {
    return Announcement.of(
        SpokenMenu.turnToChoose(controls),
        controls.either(
            "wische nach rechts oder links zum Ändern,", "Pfeil hoch oder runter zum Ändern,"),
        SpokenMenu.tapToConfirm(controls) + ".");
  }

  static String nameOf(LevelSize size) {
    return switch (size) {
      case SMALL -> "Klein";
      case MEDIUM -> "Mittel";
      case LARGE -> "Groß";
    };
  }

  static String labelOf(RandomMenuItem item, Mood mood) {
    return switch (item) {
      case BACK -> "Zurück";
      case SIZE -> "Levelgröße";
      case ZOMBIES -> EnemyNames.of(EnemyKind.ZOMBIE, mood).plural();
      case DOGS -> EnemyNames.of(EnemyKind.DOG, mood).plural();
      case START -> "Start";
    };
  }

  static Optional<String> valueOf(RandomMenuItem item, RandomSetup setup, Mood mood) {
    return switch (item) {
      case BACK -> Optional.empty();
      case SIZE -> Optional.of(nameOf(setup.size()));
      case ZOMBIES -> Optional.of(countOf(setup.zombies()));
      case DOGS -> Optional.of(countOf(setup.dogs()));
      case START -> Optional.of(startValueOf(setup, mood));
    };
  }

  static String stateOf(RandomMenuItem item, RandomSetup setup, Mood mood) {
    return labelOf(item, mood) + valueOf(item, setup, mood).map(value -> ": " + value).orElse("");
  }

  static Button buttonOf(RandomMenuItem item, RandomSetup setup, Mood mood) {
    return new Button(labelOf(item, mood), valueOf(item, setup, mood));
  }

  static String loweredTo(EnemyKind kind, int count, Mood mood) {
    return EnemyNames.of(kind, mood).plural() + " auf " + count + " gesenkt.";
  }

  private static String startValueOf(RandomSetup setup, Mood mood) {
    String zombies = counted(EnemyKind.ZOMBIE, setup.zombies(), mood);
    String start = nameOf(setup.size()) + ", " + zombies;
    if (setup.dogs().equals(NONE)) {
      return start;
    }
    return start + ", " + counted(EnemyKind.DOG, setup.dogs(), mood);
  }

  private static String countOf(EnemyCount count) {
    return switch (count) {
      case EnemyCount.Exact exact -> String.valueOf(exact.count());
      case EnemyCount.Rolled rolled -> ROLLED;
    };
  }

  private static String counted(EnemyKind kind, EnemyCount count, Mood mood) {
    EnemyNames names = EnemyNames.of(kind, mood);
    return switch (count) {
      case EnemyCount.Exact exact ->
          exact.count() + " " + (exact.count() == 1 ? names.singular() : names.plural());
      case EnemyCount.Rolled rolled -> ROLLED_MANY + " " + names.plural();
    };
  }
}
