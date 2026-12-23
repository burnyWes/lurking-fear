package lurkingfear.game.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

class DistanceTest {

  @Test
  void rejects_negative_meters() {
    assertThatThrownBy(() -> new Distance(-0.1)).isInstanceOf(IllegalArgumentException.class);
  }

  @Test
  void picks_the_shorter_of_two_distances() {
    assertThat(new Distance(2).shorterOf(new Distance(3))).isEqualTo(new Distance(2));
    assertThat(new Distance(3).shorterOf(new Distance(2))).isEqualTo(new Distance(2));
  }

  @Test
  void reducing_never_goes_below_zero() {
    assertThat(new Distance(3).reducedBy(new Distance(0.5))).isEqualTo(new Distance(2.5));
    assertThat(new Distance(0.2).reducedBy(new Distance(0.5))).isEqualTo(new Distance(0));
  }

  @Test
  void compares_lengths() {
    assertThat(new Distance(1).isShorterThan(new Distance(2))).isTrue();
    assertThat(new Distance(2).isShorterThan(new Distance(2))).isFalse();
  }
}
