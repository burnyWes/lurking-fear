package lurkingfear.game.domain;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class GestureTest {

  @Test
  void taps_anywhere_count_as_a_tap() {
    assertThat(Gesture.TAP_TOP.isTap()).isTrue();
    assertThat(Gesture.TAP_BOTTOM.isTap()).isTrue();
    assertThat(Gesture.SWIPE_DOWN.isTap()).isFalse();
  }

  @Test
  void a_two_finger_tap_is_no_tap_for_the_menus() {
    assertThat(Gesture.TWO_FINGER_TAP.isTap()).isFalse();
  }
}
