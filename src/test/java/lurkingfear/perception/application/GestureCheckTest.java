package lurkingfear.perception.application;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Optional;
import lurkingfear.perception.domain.Gesture;
import org.junit.jupiter.api.Test;

class GestureCheckTest {

  private final RecordingSpeaker speaker = new RecordingSpeaker();
  private final GestureCheck gestureCheck = new GestureCheck(speaker);

  @Test
  void asks_to_turn_off_voiceover_when_it_begins() {
    gestureCheck.begin();

    assertThat(speaker.spoken())
        .containsExactly(
            "VoiceOver jetzt mit Dreifachklick ausschalten. Danach wird jede Geste angesagt."
                + " Oben tippen startet den Richtungstest.");
  }

  @Test
  void announces_swipe_down() {
    gestureCheck.announce(Optional.of(Gesture.SWIPE_DOWN));

    assertThat(speaker.lastSpoken()).isEqualTo("Wischen nach unten");
  }

  @Test
  void announces_swipe_right() {
    gestureCheck.announce(Optional.of(Gesture.SWIPE_RIGHT));

    assertThat(speaker.lastSpoken()).isEqualTo("Wischen nach rechts");
  }

  @Test
  void announces_swipe_left() {
    gestureCheck.announce(Optional.of(Gesture.SWIPE_LEFT));

    assertThat(speaker.lastSpoken()).isEqualTo("Wischen nach links");
  }

  @Test
  void announces_tap_top() {
    gestureCheck.announce(Optional.of(Gesture.TAP_TOP));

    assertThat(speaker.lastSpoken()).isEqualTo("Tippen oben");
  }

  @Test
  void announces_tap_bottom() {
    gestureCheck.announce(Optional.of(Gesture.TAP_BOTTOM));

    assertThat(speaker.lastSpoken()).isEqualTo("Tippen unten");
  }

  @Test
  void announces_unrecognized_touch() {
    gestureCheck.announce(Optional.empty());

    assertThat(speaker.lastSpoken()).isEqualTo("Nicht erkannt");
  }
}
