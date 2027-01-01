package lurkingfear.game.domain;

import java.util.Objects;
import java.util.Optional;

public record EventField(FieldNumber number, FieldKind kind, Optional<ChainLink> armedAfter) {

  public EventField {
    Objects.requireNonNull(number);
    Objects.requireNonNull(kind);
    Objects.requireNonNull(armedAfter);
    if (armedAfter.isPresent() && kind != FieldKind.TRIGGER) {
      throw new IllegalArgumentException("only a trigger field waits for a link of the chain");
    }
  }

  public static EventField of(int number, FieldKind kind) {
    return new EventField(FieldNumber.of(number), kind, Optional.empty());
  }

  public static EventField trigger(int number, ChainLink armedAfter) {
    return new EventField(FieldNumber.of(number), FieldKind.TRIGGER, Optional.of(armedAfter));
  }
}
