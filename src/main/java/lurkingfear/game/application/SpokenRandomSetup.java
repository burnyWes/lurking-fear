package lurkingfear.game.application;

import java.util.Optional;
import lurkingfear.game.domain.Announcement;
import lurkingfear.game.domain.Button;
import lurkingfear.game.domain.EnemyKind;
import lurkingfear.game.domain.LevelSize;
import lurkingfear.game.domain.Mood;
import lurkingfear.game.domain.RandomMenuItem;
import lurkingfear.game.domain.RandomSetup;
import lurkingfear.game.domain.ZombieCount;

final class SpokenRandomSetup {

  static final String TITLE = "Zufallsmodus";

  private static final String ROLLED = "Zufällig";
  private static final String ROLLED_MANY = "zufällig viele";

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
      case ZOMBIES -> zombieNames(mood).plural();
      case START -> "Start";
    };
  }

  static Optional<String> valueOf(RandomMenuItem item, RandomSetup setup, Mood mood) {
    return switch (item) {
      case BACK -> Optional.empty();
      case SIZE -> Optional.of(nameOf(setup.size()));
      case ZOMBIES -> Optional.of(countOf(setup.zombies()));
      case START ->
          Optional.of(nameOf(setup.size()) + ", " + countedZombies(setup.zombies(), mood));
    };
  }

  static String stateOf(RandomMenuItem item, RandomSetup setup, Mood mood) {
    return labelOf(item, mood) + valueOf(item, setup, mood).map(value -> ": " + value).orElse("");
  }

  static Button buttonOf(RandomMenuItem item, RandomSetup setup, Mood mood) {
    return new Button(labelOf(item, mood), valueOf(item, setup, mood));
  }

  static String loweredTo(int zombies, Mood mood) {
    return zombieNames(mood).plural() + " auf " + zombies + " gesenkt.";
  }

  private static String countOf(ZombieCount zombies) {
    return switch (zombies) {
      case ZombieCount.Exact exact -> String.valueOf(exact.count());
      case ZombieCount.Rolled rolled -> ROLLED;
    };
  }

  private static String countedZombies(ZombieCount zombies, Mood mood) {
    EnemyNames names = zombieNames(mood);
    return switch (zombies) {
      case ZombieCount.Exact exact ->
          exact.count() + " " + (exact.count() == 1 ? names.singular() : names.plural());
      case ZombieCount.Rolled rolled -> ROLLED_MANY + " " + names.plural();
    };
  }

  private static EnemyNames zombieNames(Mood mood) {
    return EnemyNames.of(EnemyKind.ZOMBIE, mood);
  }
}
