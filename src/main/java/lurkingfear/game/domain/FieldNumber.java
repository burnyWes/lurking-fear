package lurkingfear.game.domain;

import java.util.Optional;

public record FieldNumber(int value) {

  private static final int LOWEST = 1;
  private static final int HIGHEST = 9;

  public FieldNumber {
    if (value < LOWEST || value > HIGHEST) {
      throw new IllegalArgumentException("a field is numbered from 1 to 9: " + value);
    }
  }

  public static FieldNumber of(int value) {
    return new FieldNumber(value);
  }

  static Optional<FieldNumber> drawnAs(char symbol) {
    int digit = symbol - '0';
    return digit >= LOWEST && digit <= HIGHEST
        ? Optional.of(new FieldNumber(digit))
        : Optional.empty();
  }
}
