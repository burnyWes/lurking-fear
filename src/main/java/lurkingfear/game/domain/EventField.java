package lurkingfear.game.domain;

import java.util.Objects;

public record EventField(FieldNumber number, FieldKind kind) {

  public EventField {
    Objects.requireNonNull(number);
    Objects.requireNonNull(kind);
  }

  public static EventField of(int number, FieldKind kind) {
    return new EventField(FieldNumber.of(number), kind);
  }
}
