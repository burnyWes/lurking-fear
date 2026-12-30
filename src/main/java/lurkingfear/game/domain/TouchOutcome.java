package lurkingfear.game.domain;

public sealed interface TouchOutcome {

  record HoldStarted(TouchSample start, ScreenSize screen) implements TouchOutcome {}

  record HoldEnded() implements TouchOutcome {}

  record Recognized(Gesture gesture) implements TouchOutcome {}

  record Panned(double rightward, double downward, ScreenArea frame) implements TouchOutcome {}

  record Pinched(
      ScreenPoint midpointBefore, ScreenPoint midpointAfter, double spread, ScreenArea frame)
      implements TouchOutcome {}

  record Rotated(Angle turned) implements TouchOutcome {}
}
