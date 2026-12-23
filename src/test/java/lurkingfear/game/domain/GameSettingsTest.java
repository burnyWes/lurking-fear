package lurkingfear.game.domain;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class GameSettingsTest {

  @Test
  void vibration_is_on_by_default() {
    assertThat(GameSettings.defaults().vibration()).isTrue();
    assertThat(GameSettings.defaults().audio()).isEqualTo(AudioSettings.defaults());
  }

  @Test
  void toggling_the_vibration_keeps_the_audio() {
    GameSettings toggled = GameSettings.defaults().withVibrationToggled();

    assertThat(toggled.vibration()).isFalse();
    assertThat(toggled.audio()).isEqualTo(AudioSettings.defaults());
    assertThat(toggled.withVibrationToggled()).isEqualTo(GameSettings.defaults());
  }

  @Test
  void changing_the_audio_keeps_the_vibration() {
    AudioSettings slower = AudioSettings.defaults().slower();

    GameSettings changed = GameSettings.defaults().withVibrationToggled().withAudio(slower);

    assertThat(changed).isEqualTo(new GameSettings(slower, false));
  }
}
