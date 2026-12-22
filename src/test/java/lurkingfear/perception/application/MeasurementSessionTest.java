package lurkingfear.perception.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalStateException;

import java.util.List;
import lurkingfear.perception.domain.ScreenSize;
import lurkingfear.perception.domain.TouchSample;
import lurkingfear.perception.domain.TouchTrace;
import org.junit.jupiter.api.Test;

class MeasurementSessionTest {

  private static final ScreenSize SCREEN = new ScreenSize(400, 800);
  private static final TouchTrace TAP_TOP = trace(200, 100, 200, 100);
  private static final TouchTrace TAP_BOTTOM = trace(200, 700, 200, 700);
  private static final TouchTrace SWIPE_DOWN = trace(200, 300, 200, 450);
  private static final TouchTrace SWIPE_RIGHT = trace(100, 400, 250, 400);
  private static final TouchTrace DIAGONAL = trace(200, 400, 300, 500);

  private final RecordingSpeaker speaker = new RecordingSpeaker();
  private final RecordingMeasurement first = new RecordingMeasurement();
  private final RecordingMeasurement second = new RecordingMeasurement();
  private final MeasurementSession session =
      new MeasurementSession(new GestureCheck(speaker), speaker, List.of(first, second));

  @Test
  void starts_with_the_gesture_check() {
    session.begin();

    assertThat(speaker.lastSpoken()).startsWith("VoiceOver jetzt");
  }

  @Test
  void gesture_check_announces_every_gesture() {
    session.begin();

    session.onTouch(SWIPE_DOWN, SCREEN);

    assertThat(speaker.lastSpoken()).isEqualTo("Wischen nach unten");
    assertThat(first.calls()).isEmpty();
  }

  @Test
  void tap_top_moves_from_gesture_check_to_first_measurement() {
    session.begin();

    session.onTouch(TAP_TOP, SCREEN);

    assertThat(first.calls()).containsExactly("begin");
  }

  @Test
  void swipe_down_shoots_in_a_measurement() {
    session.begin();
    session.onTouch(TAP_TOP, SCREEN);

    session.onTouch(SWIPE_DOWN, SCREEN);

    assertThat(first.calls()).containsExactly("begin", "shoot");
  }

  @Test
  void tap_bottom_repeats_the_current_measurement() {
    session.begin();
    session.onTouch(TAP_TOP, SCREEN);

    session.onTouch(TAP_BOTTOM, SCREEN);

    assertThat(first.calls()).containsExactly("begin", "stop", "begin");
  }

  @Test
  void tap_top_stops_current_and_begins_next_measurement() {
    session.begin();
    session.onTouch(TAP_TOP, SCREEN);

    session.onTouch(TAP_TOP, SCREEN);

    assertThat(first.calls()).containsExactly("begin", "stop");
    assertThat(second.calls()).containsExactly("begin");
  }

  @Test
  void tap_top_after_last_measurement_ends_the_session() {
    session.begin();
    session.onTouch(TAP_TOP, SCREEN);
    session.onTouch(TAP_TOP, SCREEN);

    session.onTouch(TAP_TOP, SCREEN);

    assertThat(second.calls()).containsExactly("begin", "stop");
    assertThat(speaker.lastSpoken())
        .isEqualTo("Alle Messungen beendet. Unten tippen wiederholt die letzte Messung.");
  }

  @Test
  void frames_reach_only_the_running_measurement() {
    session.begin();
    session.onFrame();
    session.onTouch(TAP_TOP, SCREEN);

    session.onFrame();

    assertThat(first.calls()).containsExactly("begin", "frame");
    assertThat(second.calls()).isEmpty();
  }

  @Test
  void unassigned_gesture_in_a_measurement_is_announced() {
    session.begin();
    session.onTouch(TAP_TOP, SCREEN);

    session.onTouch(SWIPE_RIGHT, SCREEN);

    assertThat(speaker.lastSpoken()).isEqualTo("Wischen nach rechts");
  }

  @Test
  void unrecognized_touch_is_announced() {
    session.begin();

    session.onTouch(DIAGONAL, SCREEN);

    assertThat(speaker.lastSpoken()).isEqualTo("Nicht erkannt");
  }

  @Test
  void measurement_that_fails_to_begin_does_not_run() {
    MeasurementSession failing =
        new MeasurementSession(
            new GestureCheck(speaker), speaker, List.of(new FailingMeasurement()));
    failing.begin();

    assertThatIllegalStateException().isThrownBy(() -> failing.onTouch(TAP_TOP, SCREEN));
    failing.onFrame();
    failing.onTouch(SWIPE_DOWN, SCREEN);

    assertThat(speaker.lastSpoken()).isEqualTo("Wischen nach unten");
  }

  private static TouchTrace trace(double fromX, double fromY, double toX, double toY) {
    return new TouchTrace(new TouchSample(fromX, fromY, 0), new TouchSample(toX, toY, 150));
  }
}
