package lurkingfear.game.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

import java.util.List;
import java.util.Optional;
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
  void two_fingers_swiping_up_make_a_two_finger_swipe_up() {
    session.fingerDown(FIRST, at(600, 1000), SCREEN);
    session.fingerDown(SECOND, at(620, 1020), SCREEN);
    session.fingerMoved(FIRST, at(500, 1100), SCREEN);
    session.fingerMoved(SECOND, at(520, 1120), SCREEN);

    assertThat(session.fingerUp(FIRST, at(400, 1200), SCREEN)).isEmpty();
    assertThat(session.fingerUp(SECOND, at(420, 1220), SCREEN))
        .containsExactly(new TouchOutcome.Recognized(Gesture.TWO_FINGER_SWIPE_UP));
  }

  @Test
  void the_two_finger_swipe_up_does_not_care_which_finger_lifts_first() {
    session.fingerDown(FIRST, at(600, 1000), SCREEN);
    session.fingerDown(SECOND, at(620, 1020), SCREEN);

    assertThat(session.fingerUp(SECOND, at(420, 1220), SCREEN)).isEmpty();
    assertThat(session.fingerUp(FIRST, at(400, 1240), SCREEN))
        .containsExactly(new TouchOutcome.Recognized(Gesture.TWO_FINGER_SWIPE_UP));
  }

  @Test
  void one_finger_swiping_up_beside_a_resting_one_makes_no_gesture() {
    session.fingerDown(FIRST, at(600, 1000), SCREEN);
    session.fingerDown(SECOND, at(620, 1020), SCREEN);

    session.fingerUp(FIRST, at(400, 1200), SCREEN);
    assertThat(session.fingerUp(SECOND, at(610, 1600), SCREEN)).isEmpty();
  }

  @Test
  void a_finger_swiping_down_spoils_the_two_finger_swipe_up() {
    session.fingerDown(FIRST, at(600, 1000), SCREEN);
    session.fingerDown(SECOND, at(420, 1020), SCREEN);

    session.fingerUp(FIRST, at(400, 1200), SCREEN);
    assertThat(session.fingerUp(SECOND, at(620, 1220), SCREEN)).isEmpty();
  }

  @Test
  void a_two_finger_swipe_up_leaves_no_trace_for_the_next_touch() {
    session.fingerDown(FIRST, at(600, 1000), SCREEN);
    session.fingerDown(SECOND, at(620, 1020), SCREEN);
    session.fingerUp(FIRST, at(400, 1200), SCREEN);
    session.fingerUp(SECOND, at(420, 1220), SCREEN);

    session.fingerDown(FIRST, at(600, 2000), SCREEN);
    session.fingerDown(SECOND, at(620, 2020), SCREEN);
    session.fingerUp(FIRST, at(610, 2100), SCREEN);
    assertThat(session.fingerUp(SECOND, at(420, 2220), SCREEN)).isEmpty();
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

  private static final ScreenArea FRAME = new ScreenArea(0, 100, 400, 500);
  private static final ScreenSize WITH_MAP = new ScreenSize(400, 800, Optional.of(FRAME));

  @Test
  void a_finger_moving_on_the_map_pans_by_its_step_since_the_last_sample() {
    session.fingerDown(FIRST, new TouchSample(200, 300, 0), WITH_MAP);

    assertThat(session.fingerMoved(FIRST, new TouchSample(210, 290, 20), WITH_MAP))
        .containsExactly(new TouchOutcome.Panned(10, -10, FRAME));
    assertThat(session.fingerMoved(FIRST, new TouchSample(215, 300, 40), WITH_MAP))
        .containsExactly(new TouchOutcome.Panned(5, 10, FRAME));
  }

  @Test
  void a_finger_landing_beside_the_map_or_without_one_pans_nothing_and_still_swipes() {
    session.fingerDown(FIRST, new TouchSample(200, 700, 0), WITH_MAP);
    assertThat(session.fingerMoved(FIRST, new TouchSample(200, 650, 50), WITH_MAP)).isEmpty();
    assertThat(session.fingerUp(FIRST, new TouchSample(200, 550, 100), WITH_MAP))
        .containsExactly(
            new TouchOutcome.HoldEnded(), new TouchOutcome.Recognized(Gesture.SWIPE_UP));

    session.fingerDown(FIRST, new TouchSample(200, 300, 1000), SCREEN);
    assertThat(session.fingerMoved(FIRST, new TouchSample(200, 250, 1050), SCREEN)).isEmpty();
  }

  @Test
  void a_swipe_begun_on_the_map_only_ends_the_hold() {
    session.fingerDown(FIRST, new TouchSample(200, 400, 0), WITH_MAP);
    session.fingerMoved(FIRST, new TouchSample(200, 300, 100), WITH_MAP);

    assertThat(session.fingerUp(FIRST, new TouchSample(200, 250, 150), WITH_MAP))
        .containsExactly(new TouchOutcome.HoldEnded());
  }

  @Test
  void a_tap_on_the_map_is_still_a_tap() {
    session.fingerDown(FIRST, new TouchSample(200, 300, 0), WITH_MAP);
    assertThat(session.fingerUp(FIRST, new TouchSample(200, 300, 100), WITH_MAP))
        .containsExactly(
            new TouchOutcome.HoldEnded(), new TouchOutcome.Recognized(Gesture.TAP_TOP));

    session.fingerDown(FIRST, new TouchSample(200, 500, 1000), WITH_MAP);
    assertThat(session.fingerUp(FIRST, new TouchSample(200, 500, 1100), WITH_MAP))
        .containsExactly(
            new TouchOutcome.HoldEnded(), new TouchOutcome.Recognized(Gesture.TAP_BOTTOM));
  }

  @Test
  void two_fingers_on_the_map_pinch_around_their_midpoint() {
    session.fingerDown(FIRST, new TouchSample(150, 300, 0), WITH_MAP);
    session.fingerDown(SECOND, new TouchSample(250, 300, 10), WITH_MAP);

    assertThat(session.fingerMoved(SECOND, new TouchSample(350, 300, 30), WITH_MAP))
        .containsExactly(
            new TouchOutcome.Pinched(
                new ScreenPoint(200, 300), new ScreenPoint(250, 300), 2, FRAME),
            new TouchOutcome.Rotated(new Angle(0)));
    assertThat(session.fingerMoved(FIRST, new TouchSample(250, 300, 40), WITH_MAP))
        .containsExactly(
            new TouchOutcome.Pinched(
                new ScreenPoint(250, 300), new ScreenPoint(300, 300), 0.5, FRAME),
            new TouchOutcome.Rotated(new Angle(0)));
  }

  @Test
  void two_fingers_turning_clockwise_on_screen_rotate_by_the_turn_of_the_line_between_them() {
    session.fingerDown(FIRST, new TouchSample(100, 400, 0), SCREEN);
    session.fingerDown(SECOND, new TouchSample(300, 400, 10), SCREEN);

    List<TouchOutcome> moved =
        session.fingerMoved(
            SECOND, new TouchSample(300, 400 + 200 * Math.tan(Math.toRadians(12)), 30), SCREEN);

    assertThat(moved).hasSize(1);
    assertThat(((TouchOutcome.Rotated) moved.getFirst()).turned().degrees())
        .isCloseTo(12, within(1e-9));
  }

  @Test
  void turning_anticlockwise_rotates_by_a_negative_angle() {
    session.fingerDown(FIRST, new TouchSample(100, 400, 0), SCREEN);
    session.fingerDown(SECOND, new TouchSample(300, 400, 10), SCREEN);

    List<TouchOutcome> moved =
        session.fingerMoved(
            SECOND, new TouchSample(300, 400 - 200 * Math.tan(Math.toRadians(6)), 30), SCREEN);

    assertThat(((TouchOutcome.Rotated) moved.getFirst()).turned().degrees())
        .isCloseTo(-6, within(1e-9));
  }

  @Test
  void setting_down_a_new_pair_of_fingers_turns_nothing() {
    session.fingerDown(FIRST, new TouchSample(100, 400, 0), SCREEN);
    session.fingerDown(SECOND, new TouchSample(300, 400, 10), SCREEN);
    session.fingerUp(SECOND, new TouchSample(300, 400, 900), SCREEN);
    session.fingerUp(FIRST, new TouchSample(100, 400, 950), SCREEN);

    assertThat(session.fingerDown(FIRST, new TouchSample(200, 300, 1000), SCREEN))
        .doesNotHaveAnyElementsOfTypes(TouchOutcome.Rotated.class);
    assertThat(session.fingerDown(SECOND, new TouchSample(220, 500, 1010), SCREEN))
        .doesNotHaveAnyElementsOfTypes(TouchOutcome.Rotated.class);
    assertThat(session.fingerMoved(SECOND, new TouchSample(220, 500, 1030), SCREEN))
        .containsExactly(new TouchOutcome.Rotated(new Angle(0)));
  }

  @Test
  void a_single_finger_without_a_map_turns_nothing() {
    session.fingerDown(FIRST, new TouchSample(100, 400, 0), SCREEN);

    assertThat(session.fingerMoved(FIRST, new TouchSample(150, 450, 20), SCREEN)).isEmpty();
  }

  @Test
  void lifting_the_second_finger_lets_the_first_pan_again() {
    session.fingerDown(FIRST, new TouchSample(150, 300, 0), WITH_MAP);
    session.fingerDown(SECOND, new TouchSample(250, 300, 10), WITH_MAP);
    session.fingerMoved(FIRST, new TouchSample(140, 300, 20), WITH_MAP);
    session.fingerUp(SECOND, new TouchSample(250, 300, 500), WITH_MAP);

    assertThat(session.fingerMoved(FIRST, new TouchSample(160, 310, 600), WITH_MAP))
        .containsExactly(new TouchOutcome.Panned(20, 10, FRAME));
  }

  @Test
  void moves_of_unknown_or_further_fingers_do_nothing() {
    assertThat(session.fingerMoved(FIRST, new TouchSample(150, 300, 0), WITH_MAP)).isEmpty();

    session.fingerDown(FIRST, new TouchSample(150, 300, 0), WITH_MAP);
    session.fingerDown(SECOND, new TouchSample(250, 300, 10), WITH_MAP);
    session.fingerDown(THIRD, new TouchSample(200, 350, 20), WITH_MAP);

    assertThat(session.fingerMoved(THIRD, new TouchSample(220, 360, 30), WITH_MAP)).isEmpty();
  }

  private static TouchSample at(double y, long timeMillis) {
    return new TouchSample(200, y, timeMillis);
  }
}
