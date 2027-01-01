package lurkingfear.game.infrastructure.keyboard;

import java.util.Optional;
import lurkingfear.game.domain.Key;

final class KeyCodes {

  private KeyCodes() {}

  static Optional<Key> keyOf(String code) {
    return Optional.ofNullable(
        switch (code) {
          case "ArrowLeft" -> Key.ARROW_LEFT;
          case "ArrowRight" -> Key.ARROW_RIGHT;
          case "ArrowUp" -> Key.ARROW_UP;
          case "ArrowDown" -> Key.ARROW_DOWN;
          case "Space" -> Key.SPACE;
          case "Enter", "NumpadEnter" -> Key.ENTER;
          case "Escape" -> Key.ESCAPE;
          case "ShiftLeft", "ShiftRight" -> Key.SHIFT;
          case "KeyI" -> Key.I;
          case "KeyR" -> Key.R;
          case "KeyC" -> Key.C;
          case "KeyM" -> Key.M;
          case "KeyU" -> Key.U;
          case "KeyH" -> Key.H;
          case "KeyW" -> Key.W;
          case "KeyA" -> Key.A;
          case "KeyS" -> Key.S;
          case "KeyD" -> Key.D;
          default -> null;
        });
  }
}
