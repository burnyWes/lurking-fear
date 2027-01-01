package lurkingfear.game.domain;

import java.util.Optional;

public enum PasswordStroke {
  UP("↑"),
  DOWN("↓"),
  LEFT("←"),
  RIGHT("→");

  private final String arrow;

  PasswordStroke(String arrow) {
    this.arrow = arrow;
  }

  public String arrow() {
    return arrow;
  }

  public static Optional<PasswordStroke> ofGesture(Gesture gesture) {
    return switch (gesture) {
      case SWIPE_UP -> Optional.of(UP);
      case SWIPE_DOWN -> Optional.of(DOWN);
      case SWIPE_LEFT -> Optional.of(LEFT);
      case SWIPE_RIGHT -> Optional.of(RIGHT);
      case TAP_TOP, TAP_BOTTOM, TWO_FINGER_TAP, TWO_FINGER_SWIPE_UP -> Optional.empty();
    };
  }
}
