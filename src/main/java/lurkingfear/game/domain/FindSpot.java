package lurkingfear.game.domain;

import java.util.Objects;
import java.util.Optional;

public record FindSpot(FindSpotLetter letter, Optional<Find> find) {

  public FindSpot {
    Objects.requireNonNull(letter);
    Objects.requireNonNull(find);
  }

  public static FindSpot holding(char letter, Find find) {
    return new FindSpot(FindSpotLetter.of(letter), Optional.of(find));
  }

  public static FindSpot empty(char letter) {
    return new FindSpot(FindSpotLetter.of(letter), Optional.empty());
  }
}
