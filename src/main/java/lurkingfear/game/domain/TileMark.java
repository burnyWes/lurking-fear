package lurkingfear.game.domain;

import java.util.Arrays;
import java.util.Optional;

public enum TileMark {
  PLAYER('P'),
  ZOMBIE('Z'),
  EXIT('E'),
  SAFE('T'),
  DOG_ENTRANCE('H');

  private final char symbol;

  TileMark(char symbol) {
    this.symbol = symbol;
  }

  public boolean allowsSeveral() {
    return this == ZOMBIE;
  }

  static Optional<TileMark> drawnAs(char symbol) {
    return Arrays.stream(values()).filter(mark -> mark.symbol == symbol).findFirst();
  }
}
