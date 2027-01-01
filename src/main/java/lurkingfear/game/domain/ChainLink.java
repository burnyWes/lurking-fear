package lurkingfear.game.domain;

import java.util.Objects;

public sealed interface ChainLink {

  ChainLink SAFE = new Safe();
  ChainLink EXIT = new Exit();

  static ChainLink field(int number) {
    return new Field(FieldNumber.of(number));
  }

  record Field(FieldNumber number) implements ChainLink {

    public Field {
      Objects.requireNonNull(number);
    }
  }

  record Safe() implements ChainLink {}

  record Exit() implements ChainLink {}
}
