package lurkingfear.perception.domain;

import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

import org.junit.jupiter.api.Test;

class GestureThresholdsTest {

  @Test
  void rejects_swipe_minimum_not_beyond_tap_limit() {
    assertThatIllegalArgumentException()
        .isThrownBy(() ->
            new GestureThresholds(
                new Distance(50),
                new Milliseconds(300),
                new Distance(50),
                new Milliseconds(800),
                2));
  }

  @Test
  void rejects_axis_dominance_below_one() {
    assertThatIllegalArgumentException()
        .isThrownBy(() ->
            new GestureThresholds(
                new Distance(20),
                new Milliseconds(300),
                new Distance(60),
                new Milliseconds(800),
                0.5));
  }

  @Test
  void rejects_negative_distance() {
    assertThatIllegalArgumentException().isThrownBy(() -> new Distance(-1));
  }

  @Test
  void rejects_negative_milliseconds() {
    assertThatIllegalArgumentException().isThrownBy(() -> new Milliseconds(-1));
  }
}
