package lurkingfear.perception.application;

import lurkingfear.perception.domain.Announcement;
import lurkingfear.perception.domain.Gesture;
import lurkingfear.perception.domain.GestureRecognizer;
import lurkingfear.perception.domain.GestureThresholds;
import lurkingfear.perception.domain.ScreenSize;
import lurkingfear.perception.domain.Speaker;
import lurkingfear.perception.domain.TouchTrace;

public final class GestureCheck {

  private static final Announcement INSTRUCTIONS =
      new Announcement(
          "VoiceOver jetzt mit Dreifachklick ausschalten. Danach wird jede Geste angesagt.");
  private static final Announcement NOT_RECOGNIZED = new Announcement("Nicht erkannt");

  private final Speaker speaker;
  private final GestureRecognizer recognizer;

  public GestureCheck(Speaker speaker) {
    this.speaker = speaker;
    this.recognizer = new GestureRecognizer(GestureThresholds.standard());
  }

  public void begin() {
    speaker.say(INSTRUCTIONS);
  }

  public void onTouch(TouchTrace trace, ScreenSize screen) {
    speaker.say(
        recognizer.recognize(trace, screen).map(GestureCheck::nameOf).orElse(NOT_RECOGNIZED));
  }

  private static Announcement nameOf(Gesture gesture) {
    return new Announcement(
        switch (gesture) {
          case SWIPE_DOWN -> "Wischen nach unten";
          case SWIPE_RIGHT -> "Wischen nach rechts";
          case SWIPE_LEFT -> "Wischen nach links";
          case TAP_TOP -> "Tippen oben";
          case TAP_BOTTOM -> "Tippen unten";
        });
  }
}
