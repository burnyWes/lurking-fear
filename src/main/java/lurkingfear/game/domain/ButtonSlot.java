package lurkingfear.game.domain;

import java.util.Objects;
import java.util.Optional;

public record ButtonSlot(Optional<Button> button) {

  public ButtonSlot {
    Objects.requireNonNull(button);
  }

  public static ButtonSlot holding(Button button) {
    return new ButtonSlot(Optional.of(button));
  }

  public static ButtonSlot empty() {
    return new ButtonSlot(Optional.empty());
  }
}
