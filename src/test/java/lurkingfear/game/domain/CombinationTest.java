package lurkingfear.game.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;
import org.junit.jupiter.api.Test;

class CombinationTest {

  @Test
  void a_combination_has_exactly_three_numbers() {
    assertThatThrownBy(() -> Combination.of(5, 10)).isInstanceOf(IllegalArgumentException.class);
    assertThatThrownBy(() -> Combination.of(5, 10, 15, 20))
        .isInstanceOf(IllegalArgumentException.class);
  }

  @Test
  void the_first_number_lies_at_least_three_steps_from_zero() {
    assertThatThrownBy(() -> Combination.of(2, 10, 20))
        .isInstanceOf(IllegalArgumentException.class);
    assertThatThrownBy(() -> Combination.of(38, 10, 20))
        .isInstanceOf(IllegalArgumentException.class);
    assertThat(Combination.of(3, 10, 20).numbers()).hasSize(3);
  }

  @Test
  void each_further_number_lies_at_least_three_steps_from_the_one_before() {
    assertThatThrownBy(() -> Combination.of(10, 12, 20))
        .isInstanceOf(IllegalArgumentException.class);
    assertThatThrownBy(() -> Combination.of(10, 20, 22))
        .isInstanceOf(IllegalArgumentException.class);
    assertThat(Combination.of(10, 13, 16).numbers()).hasSize(3);
  }

  @Test
  void a_rolled_combination_always_keeps_the_distances() {
    for (double fraction : List.of(0.0, 0.25, 0.5, 0.75, 0.999)) {
      Combination rolled = Combination.rolled(new FixedRandomness(fraction));

      assertThat(DialNumber.ZERO.stepsTo(rolled.numbers().get(0))).isGreaterThanOrEqualTo(3);
      assertThat(rolled.numbers().get(0).stepsTo(rolled.numbers().get(1)))
          .isGreaterThanOrEqualTo(3);
      assertThat(rolled.numbers().get(1).stepsTo(rolled.numbers().get(2)))
          .isGreaterThanOrEqualTo(3);
    }
  }

  @Test
  void the_roll_depends_on_chance() {
    assertThat(Combination.rolled(new FixedRandomness(0.1)))
        .isNotEqualTo(Combination.rolled(new FixedRandomness(0.6)));
  }
}
