package lurkingfear.game.domain;

public sealed interface TouchOutcome {

  record HoldStarted(TouchSample start, ScreenSize screen) implements TouchOutcome {}

  record HoldEnded() implements TouchOutcome {}

  record Recognized(Gesture gesture) implements TouchOutcome {}
}
