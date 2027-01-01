package lurkingfear.game.domain;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class PasswordStrokeTest {

  @Test
  void each_stroke_is_shown_as_its_arrow() {
    assertThat(PasswordStroke.UP.arrow()).isEqualTo("↑");
    assertThat(PasswordStroke.DOWN.arrow()).isEqualTo("↓");
    assertThat(PasswordStroke.LEFT.arrow()).isEqualTo("←");
    assertThat(PasswordStroke.RIGHT.arrow()).isEqualTo("→");
  }

  @Test
  void the_four_swipes_give_their_strokes() {
    assertThat(PasswordStroke.ofGesture(Gesture.SWIPE_UP)).contains(PasswordStroke.UP);
    assertThat(PasswordStroke.ofGesture(Gesture.SWIPE_DOWN)).contains(PasswordStroke.DOWN);
    assertThat(PasswordStroke.ofGesture(Gesture.SWIPE_LEFT)).contains(PasswordStroke.LEFT);
    assertThat(PasswordStroke.ofGesture(Gesture.SWIPE_RIGHT)).contains(PasswordStroke.RIGHT);
  }

  @Test
  void taps_give_no_stroke() {
    assertThat(PasswordStroke.ofGesture(Gesture.TAP_TOP)).isEmpty();
    assertThat(PasswordStroke.ofGesture(Gesture.TAP_BOTTOM)).isEmpty();
    assertThat(PasswordStroke.ofGesture(Gesture.TWO_FINGER_TAP)).isEmpty();
    assertThat(PasswordStroke.ofGesture(Gesture.TWO_FINGER_SWIPE_UP)).isEmpty();
  }
}
