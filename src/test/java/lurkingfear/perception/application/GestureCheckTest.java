package lurkingfear.perception.application;

import static org.assertj.core.api.Assertions.assertThat;

import lurkingfear.perception.domain.ScreenSize;
import lurkingfear.perception.domain.TouchSample;
import lurkingfear.perception.domain.TouchTrace;
import org.junit.jupiter.api.Test;

class GestureCheckTest {

  private static final ScreenSize SCREEN = new ScreenSize(400, 800);

  private final RecordingSpeaker speaker = new RecordingSpeaker();
  private final GestureCheck gestureCheck = new GestureCheck(speaker);

  @Test
  void asks_to_turn_off_voiceover_when_it_begins() {
    gestureCheck.begin();

    assertThat(speaker.spoken())
        .containsExactly(
            "VoiceOver jetzt mit Dreifachklick ausschalten. Danach wird jede Geste angesagt.");
  }

  @Test
  void announces_swipe_down() {
    gestureCheck.onTouch(trace(200, 400, 200, 550), SCREEN);

    assertThat(speaker.lastSpoken()).isEqualTo("Wischen nach unten");
  }

  @Test
  void announces_swipe_right() {
    gestureCheck.onTouch(trace(100, 400, 250, 400), SCREEN);

    assertThat(speaker.lastSpoken()).isEqualTo("Wischen nach rechts");
  }

  @Test
  void announces_swipe_left() {
    gestureCheck.onTouch(trace(250, 400, 100, 400), SCREEN);

    assertThat(speaker.lastSpoken()).isEqualTo("Wischen nach links");
  }

  @Test
  void announces_tap_top() {
    gestureCheck.onTouch(trace(200, 100, 200, 100), SCREEN);

    assertThat(speaker.lastSpoken()).isEqualTo("Tippen oben");
  }

  @Test
  void announces_tap_bottom() {
    gestureCheck.onTouch(trace(200, 700, 200, 700), SCREEN);

    assertThat(speaker.lastSpoken()).isEqualTo("Tippen unten");
  }

  @Test
  void announces_unrecognized_touch() {
    gestureCheck.onTouch(trace(200, 400, 300, 500), SCREEN);

    assertThat(speaker.lastSpoken()).isEqualTo("Nicht erkannt");
  }

  private static TouchTrace trace(double fromX, double fromY, double toX, double toY) {
    return new TouchTrace(new TouchSample(fromX, fromY, 0), new TouchSample(toX, toY, 150));
  }
}
