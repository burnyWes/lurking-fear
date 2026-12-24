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

    assertThat(changed).isEqualTo(new GameSettings(slower, false, false));
  }

  @Test
  void the_aim_assist_is_off_by_default() {
    assertThat(GameSettings.defaults().aimAssist()).isFalse();
  }

  @Test
  void toggling_the_aim_assist_keeps_audio_and_vibration() {
    GameSettings toggled = GameSettings.defaults().withAimAssistToggled();

    assertThat(toggled.aimAssist()).isTrue();
    assertThat(toggled.audio()).isEqualTo(AudioSettings.defaults());
    assertThat(toggled.vibration()).isTrue();
    assertThat(toggled.withAimAssistToggled()).isEqualTo(GameSettings.defaults());
  }

  @Test
  void changing_audio_or_vibration_keeps_the_aim_assist() {
    GameSettings aiming = GameSettings.defaults().withAimAssistToggled();

    assertThat(aiming.withVibrationToggled().aimAssist()).isTrue();
    assertThat(aiming.withAudio(AudioSettings.defaults().slower()).aimAssist()).isTrue();
  }
}
