package lurkingfear.perception.application;

import java.util.Optional;
import lurkingfear.perception.domain.Announcement;
import lurkingfear.perception.domain.Gesture;
import lurkingfear.perception.domain.Speaker;

public final class GestureCheck {

  private static final Announcement INSTRUCTIONS =
      new Announcement(
          "VoiceOver jetzt mit Dreifachklick ausschalten. Danach wird jede Geste angesagt."
              + " Oben tippen startet den Richtungstest.");
  private static final Announcement NOT_RECOGNIZED = new Announcement("Nicht erkannt");

  private final Speaker speaker;

  public GestureCheck(Speaker speaker) {
    this.speaker = speaker;
  }

  public void begin() {
    speaker.say(INSTRUCTIONS);
  }

  public void announce(Optional<Gesture> gesture) {
    speaker.say(gesture.map(GestureCheck::nameOf).orElse(NOT_RECOGNIZED));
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
