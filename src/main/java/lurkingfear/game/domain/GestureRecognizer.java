package lurkingfear.game.domain;

import java.util.Optional;

public final class GestureRecognizer {

  private final GestureThresholds thresholds;

  public GestureRecognizer(GestureThresholds thresholds) {
    this.thresholds = thresholds;
  }

  public Optional<Gesture> recognize(TouchTrace trace, ScreenSize screen) {
    if (recognizesTap(trace)) {
      return Optional.of(
          screen.isInUpperHalf(trace.start()) ? Gesture.TAP_TOP : Gesture.TAP_BOTTOM);
    }
    return recognizeSwipe(trace);
  }

  public Optional<Gesture> recognizeSwipe(TouchTrace trace) {
    return isSwipe(trace) ? swipeDirection(trace) : Optional.empty();
  }

  public boolean recognizesTap(TouchTrace trace) {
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
      return Optional.of(trace.downwardTravel() > 0 ? Gesture.SWIPE_DOWN : Gesture.SWIPE_UP);
    }
    if (horizontal >= vertical * thresholds.axisDominance()) {
      return Optional.of(trace.rightwardTravel() > 0 ? Gesture.SWIPE_RIGHT : Gesture.SWIPE_LEFT);
    }
    return Optional.empty();
  }
}
