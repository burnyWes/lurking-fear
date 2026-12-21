package lurkingfear.perception.domain;

import java.util.Optional;

public final class GestureRecognizer {

  private final GestureThresholds thresholds;

  public GestureRecognizer(GestureThresholds thresholds) {
    this.thresholds = thresholds;
  }

  public Optional<Gesture> recognize(TouchTrace trace, ScreenSize screen) {
    if (isTap(trace)) {
      return Optional.of(
          screen.isInUpperHalf(trace.start()) ? Gesture.TAP_TOP : Gesture.TAP_BOTTOM);
    }
    if (isSwipe(trace)) {
      return swipeDirection(trace);
    }
    return Optional.empty();
  }

  private boolean isTap(TouchTrace trace) {
    return trace.travel().isAtMost(thresholds.tapTravelLimit())
        && trace.duration().isAtMost(thresholds.tapDurationLimit());
  }

  private boolean isSwipe(TouchTrace trace) {
    return trace.travel().isAtLeast(thresholds.swipeMinimumTravel())
        && trace.duration().isAtMost(thresholds.swipeDurationLimit());
  }

  private Optional<Gesture> swipeDirection(TouchTrace trace) {
    double horizontal = Math.abs(trace.rightwardTravel());
    double vertical = Math.abs(trace.downwardTravel());
    if (vertical >= horizontal * thresholds.axisDominance()) {
      return trace.downwardTravel() > 0 ? Optional.of(Gesture.SWIPE_DOWN) : Optional.empty();
    }
    if (horizontal >= vertical * thresholds.axisDominance()) {
      return Optional.of(trace.rightwardTravel() > 0 ? Gesture.SWIPE_RIGHT : Gesture.SWIPE_LEFT);
    }
    return Optional.empty();
  }
}
