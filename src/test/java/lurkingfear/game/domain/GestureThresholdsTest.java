package lurkingfear.game.domain;

import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

import org.junit.jupiter.api.Test;

class GestureThresholdsTest {

  @Test
  void rejects_swipe_minimum_not_beyond_tap_limit() {
    assertThatIllegalArgumentException()
        .isThrownBy(() ->
            new GestureThresholds(
                new ScreenDistance(50),
                new Milliseconds(300),
                new ScreenDistance(50),
                new Milliseconds(800),
                2));
  }

  @Test
  void rejects_axis_dominance_below_one() {
    assertThatIllegalArgumentException()
        .isThrownBy(() ->
            new GestureThresholds(
                new ScreenDistance(20),
                new Milliseconds(300),
                new ScreenDistance(60),
                new Milliseconds(800),
                0.5));
  }

  @Test
  void rejects_negative_distance() {
    assertThatIllegalArgumentException().isThrownBy(() -> new ScreenDistance(-1));
  }

  @Test
  void rejects_negative_milliseconds() {
    assertThatIllegalArgumentException().isThrownBy(() -> new Milliseconds(-1));
  }
}
