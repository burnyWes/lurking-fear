package lurkingfear.game.domain;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class GestureRecognizerTest {

  private static final ScreenSize SCREEN = new ScreenSize(400, 800);
  private static final double CENTER_X = 200;
  private static final double CENTER_Y = 400;

  private final GestureRecognizer recognizer = new GestureRecognizer(GestureThresholds.standard());

  @Test
  void recognizes_swipe_down() {
    assertThat(recognizer.recognize(move(0, 150, 200), SCREEN)).contains(Gesture.SWIPE_DOWN);
  }

  @Test
  void recognizes_swipe_right() {
    assertThat(recognizer.recognize(move(150, 0, 200), SCREEN)).contains(Gesture.SWIPE_RIGHT);
  }

  @Test
  void recognizes_swipe_left() {
    assertThat(recognizer.recognize(move(-150, 0, 200), SCREEN)).contains(Gesture.SWIPE_LEFT);
  }

  @Test
  void recognizes_tap_in_upper_half() {
    assertThat(recognizer.recognize(touchAt(100, 5, 120), SCREEN)).contains(Gesture.TAP_TOP);
  }

  @Test
  void recognizes_tap_in_lower_half() {
    assertThat(recognizer.recognize(touchAt(700, 5, 120), SCREEN)).contains(Gesture.TAP_BOTTOM);
  }

  @Test
  void recognizes_slightly_slanted_swipe_by_its_dominant_direction() {
    assertThat(recognizer.recognize(move(40, 150, 200), SCREEN)).contains(Gesture.SWIPE_DOWN);
  }

  @Test
  void rejects_diagonal_swipe() {
    assertThat(recognizer.recognize(move(100, 100, 200), SCREEN)).isEmpty();
  }

  @Test
  void recognizes_swipe_up() {
    assertThat(recognizer.recognize(move(0, -150, 200), SCREEN)).contains(Gesture.SWIPE_UP);
  }

  @Test
  void recognizes_slightly_slanted_swipe_up() {
    assertThat(recognizer.recognize(move(-40, -150, 200), SCREEN)).contains(Gesture.SWIPE_UP);
  }

  @Test
  void rejects_movement_too_short_for_a_swipe_and_too_long_for_a_tap() {
    assertThat(recognizer.recognize(move(0, 40, 200), SCREEN)).isEmpty();
  }

  @Test
  void rejects_long_hold() {
    assertThat(recognizer.recognize(touchAt(CENTER_Y, 0, 1500), SCREEN)).isEmpty();
  }

  @Test
  void rejects_slow_swipe() {
    assertThat(recognizer.recognize(move(0, 150, 2000), SCREEN)).isEmpty();
  }

  @Test
  void accepts_swipe_exactly_at_minimum_travel() {
    double minimum = GestureThresholds.standard().swipeMinimumTravel().pixels();
    assertThat(recognizer.recognize(move(0, minimum, 200), SCREEN)).contains(Gesture.SWIPE_DOWN);
  }

  @Test
  void recognizes_a_short_still_touch_as_a_tap() {
    assertThat(recognizer.recognizesTap(touchAt(CENTER_Y, 5, 120))).isTrue();
  }

  @Test
  void a_touch_held_too_long_or_moved_too_far_is_no_tap() {
    assertThat(recognizer.recognizesTap(touchAt(CENTER_Y, 0, 500))).isFalse();
    assertThat(recognizer.recognizesTap(touchAt(CENTER_Y, 30, 120))).isFalse();
  }

  private static TouchTrace move(double horizontal, double vertical, long millis) {
    return new TouchTrace(
        new TouchSample(CENTER_X, CENTER_Y, 1000),
        new TouchSample(CENTER_X + horizontal, CENTER_Y + vertical, 1000 + millis));
  }

  private static TouchTrace touchAt(double y, double wobble, long millis) {
    return new TouchTrace(
        new TouchSample(CENTER_X, y, 1000), new TouchSample(CENTER_X + wobble, y, 1000 + millis));
  }
}
