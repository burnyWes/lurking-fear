package lurkingfear.game.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.Test;

class RandomnessTest {

  private static final Milliseconds SHORTEST = new Milliseconds(2000);
  private static final Milliseconds LONGEST = new Milliseconds(5000);

  @Test
  void duration_spans_from_shortest_to_longest() {
    assertThat(new FixedRandomness(0).durationBetween(SHORTEST, LONGEST)).isEqualTo(SHORTEST);
    assertThat(new FixedRandomness(0.5).durationBetween(SHORTEST, LONGEST))
        .isEqualTo(new Milliseconds(3500));
    assertThat(new FixedRandomness(0.9999).durationBetween(SHORTEST, LONGEST).value())
        .isBetween(4999L, 5000L);
  }

  @Test
  void picks_each_option_with_its_share_of_the_range() {
    List<String> options = List.of("a", "b", "c", "d");

    assertThat(new FixedRandomness(0).oneOf(options)).isEqualTo("a");
    assertThat(new FixedRandomness(0.3).oneOf(options)).isEqualTo("b");
    assertThat(new FixedRandomness(0.9999).oneOf(options)).isEqualTo("d");
  }

  @Test
  void whole_number_includes_both_bounds() {
    assertThat(new FixedRandomness(0).wholeNumberBetween(4, 8)).isEqualTo(4);
    assertThat(new FixedRandomness(0.5).wholeNumberBetween(4, 8)).isEqualTo(6);
    assertThat(new FixedRandomness(0.99).wholeNumberBetween(4, 8)).isEqualTo(8);
  }

  @Test
  void whole_number_between_equal_bounds_is_that_number() {
    assertThat(new FixedRandomness(0.7).wholeNumberBetween(3, 3)).isEqualTo(3);
  }
}
