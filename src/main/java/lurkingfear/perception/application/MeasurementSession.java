package lurkingfear.perception.application;

import java.util.List;
import java.util.Optional;
import lurkingfear.perception.domain.Announcement;
import lurkingfear.perception.domain.Gesture;
import lurkingfear.perception.domain.GestureRecognizer;
import lurkingfear.perception.domain.GestureThresholds;
import lurkingfear.perception.domain.ScreenSize;
import lurkingfear.perception.domain.Speaker;
import lurkingfear.perception.domain.TouchTrace;

public final class MeasurementSession {

  private static final Announcement ALL_DONE =
      new Announcement("Alle Messungen beendet. Unten tippen wiederholt die letzte Messung.");

  private enum Stage {
    GESTURE_CHECK,
    MEASURING,
    ENDED
  }

  private final GestureCheck gestureCheck;
  private final Speaker speaker;
  private final List<Measurement> measurements;
  private final GestureRecognizer recognizer = new GestureRecognizer(GestureThresholds.standard());
  private Stage stage = Stage.GESTURE_CHECK;
  private int current;

  public MeasurementSession(
      GestureCheck gestureCheck, Speaker speaker, List<Measurement> measurements) {
    if (measurements.isEmpty()) {
      throw new IllegalArgumentException("a session needs measurements");
    }
    this.gestureCheck = gestureCheck;
    this.speaker = speaker;
    this.measurements = List.copyOf(measurements);
  }

  public void begin() {
    stage = Stage.GESTURE_CHECK;
    gestureCheck.begin();
  }

  public void onFrame() {
    if (stage == Stage.MEASURING) {
      currentMeasurement().onFrame();
    }
  }

  public void onTouch(TouchTrace trace, ScreenSize screen) {
    Optional<Gesture> gesture = recognizer.recognize(trace, screen);
    if (gesture.isEmpty()) {
      gestureCheck.announce(gesture);
      return;
    }
    switch (stage) {
      case GESTURE_CHECK -> duringGestureCheck(gesture.get());
      case MEASURING -> duringMeasurement(gesture.get());
      case ENDED -> afterLastMeasurement(gesture.get());
    }
  }

  private void duringGestureCheck(Gesture gesture) {
    gestureCheck.announce(Optional.of(gesture));
    if (gesture == Gesture.TAP_TOP) {
      beginMeasurement(0);
    }
  }

  private void duringMeasurement(Gesture gesture) {
    switch (gesture) {
      case SWIPE_DOWN -> currentMeasurement().shoot();
      case TAP_TOP -> advance();
      case TAP_BOTTOM -> {
        currentMeasurement().stop();
        currentMeasurement().begin();
      }
      case SWIPE_RIGHT, SWIPE_LEFT -> gestureCheck.announce(Optional.of(gesture));
    }
  }

  private void afterLastMeasurement(Gesture gesture) {
    if (gesture == Gesture.TAP_BOTTOM) {
      beginMeasurement(current);
    } else {
      speaker.say(ALL_DONE);
    }
  }

  private void advance() {
    currentMeasurement().stop();
    if (current + 1 < measurements.size()) {
      beginMeasurement(current + 1);
    } else {
      stage = Stage.ENDED;
      speaker.say(ALL_DONE);
    }
  }

  private void beginMeasurement(int index) {
    measurements.get(index).begin();
    current = index;
    stage = Stage.MEASURING;
  }

  private Measurement currentMeasurement() {
    return measurements.get(current);
  }
}
