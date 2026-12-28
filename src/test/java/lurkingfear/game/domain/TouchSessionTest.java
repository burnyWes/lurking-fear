package lurkingfear.game.domain;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class TouchSessionTest {

  private static final ScreenSize SCREEN = new ScreenSize(400, 800);
  private static final int FIRST = 7;
  private static final int SECOND = 3;
  private static final int THIRD = 11;
  private static final TouchSample TOP_EDGE = new TouchSample(200, 100, 1000);

  private final TouchSession session =
      new TouchSession(new GestureRecognizer(GestureThresholds.standard()));

  @Test
  void the_first_finger_starts_a_hold_where_it_lands() {
    assertThat(session.fingerDown(FIRST, TOP_EDGE, SCREEN))
        .containsExactly(new TouchOutcome.HoldStarted(TOP_EDGE, SCREEN));
  }

  @Test
  void lifting_the_first_finger_after_a_swipe_ends_the_hold_and_recognizes_the_swipe() {
    session.fingerDown(FIRST, at(400, 1000), SCREEN);

    assertThat(session.fingerUp(FIRST, at(550, 1200), SCREEN))
        .containsExactly(
            new TouchOutcome.HoldEnded(), new TouchOutcome.Recognized(Gesture.SWIPE_DOWN));
  }

  @Test
  void lifting_the_first_finger_without_a_gesture_only_ends_the_hold() {
    session.fingerDown(FIRST, at(400, 1000), SCREEN);

    assertThat(session.fingerUp(FIRST, at(400, 3000), SCREEN))
        .containsExactly(new TouchOutcome.HoldEnded());
  }

  @Test
  void a_second_finger_ends_the_hold() {
    session.fingerDown(FIRST, TOP_EDGE, SCREEN);

    assertThat(session.fingerDown(SECOND, at(400, 1100), SCREEN))
        .containsExactly(new TouchOutcome.HoldEnded());
  }

  @Test
  void a_short_tap_of_a_second_finger_is_a_two_finger_tap() {
    session.fingerDown(FIRST, at(400, 1000), SCREEN);
    session.fingerDown(SECOND, at(500, 1050), SCREEN);

    assertThat(session.fingerUp(SECOND, at(500, 1200), SCREEN))
        .containsExactly(new TouchOutcome.Recognized(Gesture.TWO_FINGER_TAP));
  }

  @Test
  void a_second_finger_tapping_while_the_first_has_long_been_held_is_a_two_finger_tap() {
    session.fingerDown(FIRST, TOP_EDGE, SCREEN);
    session.fingerDown(SECOND, at(500, 9000), SCREEN);

    assertThat(session.fingerUp(SECOND, at(500, 9200), SCREEN))
        .containsExactly(new TouchOutcome.Recognized(Gesture.TWO_FINGER_TAP));
  }

  @Test
  void a_second_finger_held_too_long_or_moved_too_far_makes_no_gesture() {
    session.fingerDown(FIRST, at(400, 1000), SCREEN);
    session.fingerDown(SECOND, at(500, 1000), SCREEN);
    assertThat(session.fingerUp(SECOND, at(500, 2000), SCREEN)).isEmpty();

    session.fingerDown(SECOND, at(500, 3000), SCREEN);
    assertThat(session.fingerUp(SECOND, at(600, 3100), SCREEN)).isEmpty();
  }

  @Test
  void the_first_finger_makes_no_gesture_once_a_second_finger_has_landed() {
    session.fingerDown(FIRST, at(400, 1000), SCREEN);
    session.fingerDown(SECOND, at(500, 1050), SCREEN);
    session.fingerUp(SECOND, at(500, 1100), SCREEN);

    assertThat(session.fingerUp(FIRST, at(550, 1200), SCREEN)).isEmpty();
  }

  @Test
  void lifting_the_first_finger_before_the_second_still_makes_a_two_finger_tap() {
    session.fingerDown(FIRST, at(400, 1000), SCREEN);
    session.fingerDown(SECOND, at(500, 1050), SCREEN);

    assertThat(session.fingerUp(FIRST, at(400, 1100), SCREEN)).isEmpty();
    assertThat(session.fingerUp(SECOND, at(500, 1150), SCREEN))
        .containsExactly(new TouchOutcome.Recognized(Gesture.TWO_FINGER_TAP));
  }

  @Test
  void a_third_finger_is_ignored() {
    session.fingerDown(FIRST, at(400, 1000), SCREEN);
    session.fingerDown(SECOND, at(500, 1050), SCREEN);

    assertThat(session.fingerDown(THIRD, at(600, 1060), SCREEN)).isEmpty();
    assertThat(session.fingerUp(THIRD, at(600, 1100), SCREEN)).isEmpty();
  }

  @Test
  void cancelling_the_first_finger_ends_the_hold_without_a_gesture() {
    session.fingerDown(FIRST, at(400, 1000), SCREEN);

    assertThat(session.fingerCancelled(FIRST)).containsExactly(new TouchOutcome.HoldEnded());
  }

  @Test
  void after_all_fingers_are_lifted_the_next_touch_starts_afresh_with_one_finger() {
    session.fingerDown(FIRST, at(400, 1000), SCREEN);
    session.fingerDown(SECOND, at(500, 1050), SCREEN);
    session.fingerUp(SECOND, at(500, 1100), SCREEN);
    session.fingerUp(FIRST, at(400, 1150), SCREEN);

    assertThat(session.fingerDown(SECOND, at(400, 2000), SCREEN))
        .containsExactly(new TouchOutcome.HoldStarted(at(400, 2000), SCREEN));
    assertThat(session.fingerUp(SECOND, at(550, 2200), SCREEN))
        .containsExactly(
            new TouchOutcome.HoldEnded(), new TouchOutcome.Recognized(Gesture.SWIPE_DOWN));
  }

  @Test
  void lifting_an_unknown_finger_does_nothing() {
    assertThat(session.fingerUp(FIRST, at(400, 1000), SCREEN)).isEmpty();
    assertThat(session.fingerCancelled(FIRST)).isEmpty();
  }

  private static TouchSample at(double y, long timeMillis) {
    return new TouchSample(200, y, timeMillis);
  }
}
