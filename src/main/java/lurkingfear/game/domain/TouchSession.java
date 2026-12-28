package lurkingfear.game.domain;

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
    withSeveralFingers = true;
    return endHold();
  }

  public List<TouchOutcome> fingerMoved(int finger, TouchSample sample, ScreenSize screen) {
    if (touchedMap.isEmpty() || !fingersDown.contains(finger)) {
      return List.of();
    }
    ScreenArea frame = touchedMap.get();
    if (first.isPresent() && second.isPresent() && (isFirst(finger) || isSecond(finger))) {
      return List.of(pinch(finger, sample, frame));
    }
    if (isFirst(finger)) {
      PlacedFinger moving = first.orElseThrow();
      first = Optional.of(moving.movedTo(sample));
      return List.of(
          new TouchOutcome.Panned(
              sample.x() - moving.last().x(), sample.y() - moving.last().y(), frame));
    }
    return List.of();
  }

  public List<TouchOutcome> fingerUp(int finger, TouchSample sample, ScreenSize screen) {
    if (!fingersDown.remove(finger)) {
      return List.of();
    }
    if (isFirst(finger)) {
      TouchTrace trace = new TouchTrace(first.orElseThrow().start(), sample);
      first = Optional.empty();
      return withSeveralFingers ? List.of() : endSoloTouch(trace, screen);
    }
    if (isSecond(finger)) {
      TouchTrace trace = new TouchTrace(second.orElseThrow().start(), sample);
      second = Optional.empty();
      return recognizer.recognizesTap(trace)
          ? List.of(new TouchOutcome.Recognized(Gesture.TWO_FINGER_TAP))
          : List.of();
    }
    return List.of();
  }

  public List<TouchOutcome> fingerCancelled(int finger) {
    if (!fingersDown.remove(finger)) {
      return List.of();
    }
    if (isFirst(finger)) {
      first = Optional.empty();
      return endHold();
    }
    if (isSecond(finger)) {
      second = Optional.empty();
    }
    return List.of();
  }

  private TouchOutcome pinch(int finger, TouchSample sample, ScreenArea frame) {
    PlacedFinger one = first.orElseThrow();
    PlacedFinger other = second.orElseThrow();
    ScreenPoint midpointBefore = ScreenPoint.between(one.last(), other.last());
    double apartBefore = apart(one.last(), other.last());
    if (isFirst(finger)) {
      one = one.movedTo(sample);
      first = Optional.of(one);
    } else {
      other = other.movedTo(sample);
      second = Optional.of(other);
    }
    double apartAfter = apart(one.last(), other.last());
    double spread = apartBefore > 0 && apartAfter > 0 ? apartAfter / apartBefore : 1;
    return new TouchOutcome.Pinched(
        midpointBefore, ScreenPoint.between(one.last(), other.last()), spread, frame);
  }

  private static double apart(TouchSample one, TouchSample other) {
    return Math.hypot(other.x() - one.x(), other.y() - one.y());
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
