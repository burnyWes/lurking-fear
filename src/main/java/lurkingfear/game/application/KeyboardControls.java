package lurkingfear.game.application;

import java.util.Optional;
import lurkingfear.game.domain.Key;

final class KeyboardControls {

  private KeyboardControls() {}

  static Optional<KeyCommand> commandFor(Key key, KeyContext context, boolean repeated) {
    Optional<KeyCommand> command = commandFor(key, context);
    return repeated ? command.filter(KeyboardControls::repeatsWhileHeld) : command;
  }

  private static boolean repeatsWhileHeld(KeyCommand command) {
    return command == KeyCommand.RAISE
        || command == KeyCommand.LOWER
        || command == KeyCommand.TURN_DIAL_LEFT
        || command == KeyCommand.TURN_DIAL_RIGHT;
  }

  private static Optional<KeyCommand> commandFor(Key key, KeyContext context) {
    return switch (context) {
      case SPLASH -> inSplash(key);
      case AWAITING -> whileAwaiting(key);
      case MAIN_MENU, PLAIN_MENU -> inMenu(key);
      case ADJUSTABLE_MENU -> inAdjustableMenu(key);
      case ROUND -> inRound(key);
      case PAUSE -> inPause(key);
      case PASSWORD_ENTRY -> inPasswordEntry(key);
      case SAFE -> inSafe(key);
    };
  }

  private static Optional<KeyCommand> inSplash(Key key) {
    return switch (key) {
      case ENTER, SPACE -> Optional.of(KeyCommand.CONFIRM);
      case I -> Optional.of(KeyCommand.INFORM);
      default -> Optional.empty();
    };
  }

  private static Optional<KeyCommand> whileAwaiting(Key key) {
    return switch (key) {
      case ENTER, SPACE, ESCAPE -> Optional.of(KeyCommand.CONFIRM);
      case I -> Optional.of(KeyCommand.INFORM);
      default -> Optional.empty();
    };
  }

  private static Optional<KeyCommand> inMenu(Key key) {
    return switch (key) {
      case ENTER, SPACE -> Optional.of(KeyCommand.CONFIRM);
      case I -> Optional.of(KeyCommand.INFORM);
      case ESCAPE -> Optional.of(KeyCommand.BACK);
      case ARROW_LEFT -> Optional.of(KeyCommand.STEP_LEFT);
      case ARROW_RIGHT -> Optional.of(KeyCommand.STEP_RIGHT);
      default -> Optional.empty();
    };
  }

  private static Optional<KeyCommand> inAdjustableMenu(Key key) {
    return switch (key) {
      case ARROW_UP -> Optional.of(KeyCommand.RAISE);
      case ARROW_DOWN -> Optional.of(KeyCommand.LOWER);
      default -> inMenu(key);
    };
  }

  private static Optional<KeyCommand> inRound(Key key) {
    return switch (key) {
      case SPACE -> Optional.of(KeyCommand.SHOOT);
      case R -> Optional.of(KeyCommand.RELOAD);
      case C -> Optional.of(KeyCommand.SWITCH_WEAPON);
      case M -> Optional.of(KeyCommand.USE_MEDIKIT);
      case I -> Optional.of(KeyCommand.INFORM);
      case ESCAPE -> Optional.of(KeyCommand.PAUSE);
      default -> Optional.empty();
    };
  }

  private static Optional<KeyCommand> inPasswordEntry(Key key) {
    return switch (key) {
      case ARROW_UP -> Optional.of(KeyCommand.STROKE_UP);
      case ARROW_DOWN -> Optional.of(KeyCommand.STROKE_DOWN);
      case ARROW_LEFT -> Optional.of(KeyCommand.STROKE_LEFT);
      case ARROW_RIGHT -> Optional.of(KeyCommand.STROKE_RIGHT);
      case I -> Optional.of(KeyCommand.INFORM);
      case ESCAPE -> Optional.of(KeyCommand.BACK);
      default -> Optional.empty();
    };
  }

  private static Optional<KeyCommand> inSafe(Key key) {
    return switch (key) {
      case ARROW_LEFT -> Optional.of(KeyCommand.TURN_DIAL_LEFT);
      case ARROW_RIGHT -> Optional.of(KeyCommand.TURN_DIAL_RIGHT);
      case ARROW_DOWN -> Optional.of(KeyCommand.LEAVE_SAFE);
      case I -> Optional.of(KeyCommand.INFORM);
      case ESCAPE -> Optional.of(KeyCommand.PAUSE);
      default -> Optional.empty();
    };
  }

  private static Optional<KeyCommand> inPause(Key key) {
    return switch (key) {
      case U -> Optional.of(KeyCommand.DESCRIBE_SURROUNDINGS);
      case H -> Optional.of(KeyCommand.REPEAT_HINT);
      default -> inMenu(key);
    };
  }
}
