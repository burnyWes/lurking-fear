package lurkingfear.game.domain;

import java.util.Optional;

public record FindSpotLetter(char symbol) {

  private static final char DRAWN_SMALL = 's';
  private static final char DRAWN_MEDIUM = 'm';

  public FindSpotLetter {
    if (!isSpotLetter(symbol)) {
      throw new IllegalArgumentException(
          "a find spot is a lower case letter but s and m: " + symbol);
    }
  }

  public static FindSpotLetter of(char symbol) {
    return new FindSpotLetter(symbol);
  }

  static Optional<FindSpotLetter> drawnAs(char symbol) {
    return isSpotLetter(symbol) ? Optional.of(new FindSpotLetter(symbol)) : Optional.empty();
  }

  private static boolean isSpotLetter(char symbol) {
    return symbol >= 'a' && symbol <= 'z' && symbol != DRAWN_SMALL && symbol != DRAWN_MEDIUM;
  }
}
