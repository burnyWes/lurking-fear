package lurkingfear.game.domain;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public record Combination(List<DialNumber> numbers) {

  public static final int LENGTH = 3;

  private static final int LEAST_DISTANCE = 3;

  public Combination {
    if (numbers == null || numbers.size() != LENGTH) {
      throw new IllegalArgumentException("a combination has exactly " + LENGTH + " numbers");
    }
    DialNumber previous = DialNumber.ZERO;
    for (DialNumber number : numbers) {
      if (previous.stepsTo(number) < LEAST_DISTANCE) {
        throw new IllegalArgumentException(
            "each number lies at least " + LEAST_DISTANCE + " steps from the one before");
      }
      previous = number;
    }
    numbers = List.copyOf(numbers);
  }

  public static Combination of(int... values) {
    return new Combination(Arrays.stream(values).mapToObj(DialNumber::new).toList());
  }

  public static Combination rolled(Randomness randomness) {
    List<DialNumber> numbers = new ArrayList<>();
    DialNumber previous = DialNumber.ZERO;
    for (int place = 0; place < LENGTH; place++) {
      int offset = randomness.wholeNumberBetween(LEAST_DISTANCE, DialNumber.COUNT - LEAST_DISTANCE);
      previous = previous.plus(offset);
      numbers.add(previous);
    }
    return new Combination(numbers);
  }

  public DialNumber at(int place) {
    return numbers.get(place);
  }
}
