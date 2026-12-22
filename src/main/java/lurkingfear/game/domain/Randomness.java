package lurkingfear.game.domain;

import java.util.List;

public interface Randomness {

  double fraction();

  default Milliseconds durationBetween(Milliseconds shortest, Milliseconds longest) {
    long spread = longest.value() - shortest.value();
    return new Milliseconds(shortest.value() + (long) (spread * fraction()));
  }

  default <T> T oneOf(List<T> options) {
    return options.get((int) (options.size() * fraction()));
  }
}
