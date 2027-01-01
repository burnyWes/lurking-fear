package lurkingfear.game.domain;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

public final class TouchSession {

  private final GestureRecognizer recognizer;
  private final Set<Integer> fingersDown = new HashSet<>();
  private Optional<PlacedFinger> first = Optional.empty();
  private Optional<PlacedFinger> second = Optional.empty();
  private Optional<ScreenArea> touchedMap = Optional.empty();
  private Optional<TouchTrace> liftedPartner = Optional.empty();
  private boolean holding;
  private boolean withSeveralFingers;

  public TouchSession(GestureRecognizer recognizer) {
    this.recognizer = recognizer;
  }

  public List<TouchOutcome> fingerDown(int finger, TouchSample sample, ScreenSize screen) {
    if (fingersDown.isEmpty()) {
      fingersDown.add(finger);
      first = Optional.of(new PlacedFinger(finger, sample, sample));
      touchedMap = screen.mapFrameAt(sample);
      holding = true;
      withSeveralFingers = false;
      return List.of(new TouchOutcome.HoldStarted(sample, screen));
    }
    if (!fingersDown.add(finger) || second.isPresent()) {
      return List.of();
    }
    second = Optional.of(new PlacedFinger(finger, sample, sample));
    liftedPartner = Optional.empty();
    withSeveralFingers = true;
    return endHold();
  }

  public List<TouchOutcome> fingerMoved(int finger, TouchSample sample, ScreenSize screen) {
    if (!fingersDown.contains(finger)) {
      return List.of();
    }
    if (first.isPresent() && second.isPresent() && (isFirst(finger) || isSecond(finger))) {
      return pinch(finger, sample);
    }
    if (!isFirst(finger)) {
      return List.of();
    }
    PlacedFinger moving = first.orElseThrow();
    first = Optional.of(moving.movedTo(sample));
    return touchedMap
        .<List<TouchOutcome>>map(frame ->
            List.of(
                new TouchOutcome.Panned(
                    sample.x() - moving.last().x(), sample.y() - moving.last().y(), frame)))
        .orElse(List.of());
  }

  public List<TouchOutcome> fingerUp(int finger, TouchSample sample, ScreenSize screen) {
    if (!fingersDown.remove(finger)) {
      return List.of();
    }
    if (isFirst(finger)) {
      TouchTrace trace = new TouchTrace(first.orElseThrow().start(), sample);
      first = Optional.empty();
      return withSeveralFingers ? endPairedTouch(trace) : endSoloTouch(trace, screen);
    }
    if (isSecond(finger)) {
      TouchTrace trace = new TouchTrace(second.orElseThrow().start(), sample);
      second = Optional.empty();
      return recognizer.recognizesTap(trace)
          ? List.of(new TouchOutcome.Recognized(Gesture.TWO_FINGER_TAP))
          : endPairedTouch(trace);
    }
    return List.of();
  }

  private List<TouchOutcome> endPairedTouch(TouchTrace trace) {
    Optional<TouchTrace> partner = liftedPartner;
    if (first.isPresent() || second.isPresent()) {
      liftedPartner = Optional.of(trace);
      return List.of();
    }
    liftedPartner = Optional.empty();
    boolean bothSwipedUp = partner.filter(this::swipesUp).isPresent() && swipesUp(trace);
    return bothSwipedUp
        ? List.of(new TouchOutcome.Recognized(Gesture.TWO_FINGER_SWIPE_UP))
        : List.of();
  }

  private boolean swipesUp(TouchTrace trace) {
    return recognizer.recognizeSwipe(trace).equals(Optional.of(Gesture.SWIPE_UP));
  }

  public List<TouchOutcome> fingerCancelled(int finger) {
    if (!fingersDown.remove(finger)) {
      return List.of();
    }
    liftedPartner = Optional.empty();
    if (isFirst(finger)) {
      first = Optional.empty();
      return endHold();
    }
    if (isSecond(finger)) {
      second = Optional.empty();
    }
    return List.of();
  }

  private List<TouchOutcome> pinch(int finger, TouchSample sample) {
    PlacedFinger one = first.orElseThrow();
    PlacedFinger other = second.orElseThrow();
    ScreenPoint midpointBefore = ScreenPoint.between(one.last(), other.last());
    double apartBefore = apart(one.last(), other.last());
    double slantBefore = slant(one.last(), other.last());
    if (isFirst(finger)) {
      one = one.movedTo(sample);
      first = Optional.of(one);
    } else {
      other = other.movedTo(sample);
      second = Optional.of(other);
    }
    double apartAfter = apart(one.last(), other.last());
    double spread = apartBefore > 0 && apartAfter > 0 ? apartAfter / apartBefore : 1;
    Angle turned = new Angle(slant(one.last(), other.last()) - slantBefore);
    ScreenPoint midpointAfter = ScreenPoint.between(one.last(), other.last());
    List<TouchOutcome> outcomes = new ArrayList<>();
    touchedMap.ifPresent(frame ->
        outcomes.add(new TouchOutcome.Pinched(midpointBefore, midpointAfter, spread, frame)));
    outcomes.add(new TouchOutcome.Rotated(turned));
    return outcomes;
  }

  private static double apart(TouchSample one, TouchSample other) {
    return Math.hypot(other.x() - one.x(), other.y() - one.y());
  }

  private static double slant(TouchSample one, TouchSample other) {
    return Math.toDegrees(Math.atan2(other.y() - one.y(), other.x() - one.x()));
  }

  private List<TouchOutcome> endSoloTouch(TouchTrace trace, ScreenSize screen) {
    holding = false;
    return recognizer
        .recognize(trace, screen)
        .filter(gesture -> touchedMap.isEmpty() || gesture.isTap())
        .<List<TouchOutcome>>map(
            gesture -> List.of(new TouchOutcome.HoldEnded(), new TouchOutcome.Recognized(gesture)))
        .orElse(List.of(new TouchOutcome.HoldEnded()));
  }

  private List<TouchOutcome> endHold() {
    if (!holding) {
      return List.of();
    }
    holding = false;
    return List.of(new TouchOutcome.HoldEnded());
  }

  private boolean isFirst(int finger) {
    return first.filter(placed -> placed.id() == finger).isPresent();
  }

  private boolean isSecond(int finger) {
    return second.filter(placed -> placed.id() == finger).isPresent();
  }

  private record PlacedFinger(int id, TouchSample start, TouchSample last) {

    PlacedFinger movedTo(TouchSample sample) {
      return new PlacedFinger(id, start, sample);
    }
  }
}
