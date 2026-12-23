package lurkingfear.game.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

class AudioSettingsTest {

  private final AudioSettings defaults = AudioSettings.defaults();

  @Test
  void starts_with_music_at_half_and_speech_and_effects_at_full() {
    assertThat(defaults.settingOf(AudioChannel.MUSIC))
        .isEqualTo(new ChannelSetting(true, new Volume(50)));
    assertThat(defaults.settingOf(AudioChannel.SPEECH))
        .isEqualTo(new ChannelSetting(true, Volume.FULL));
    assertThat(defaults.settingOf(AudioChannel.EFFECTS))
        .isEqualTo(new ChannelSetting(true, Volume.FULL));
  }

  @Test
  void speech_cannot_be_switched_off() {
    assertThat(defaults.canSwitchOff(AudioChannel.SPEECH)).isFalse();
    assertThatThrownBy(() -> defaults.toggled(AudioChannel.SPEECH))
        .isInstanceOf(IllegalStateException.class);
    assertThatThrownBy(() ->
            new AudioSettings(
                defaults.music(), new ChannelSetting(false, Volume.FULL), defaults.effects()))
        .isInstanceOf(IllegalArgumentException.class);
  }

  @Test
  void music_and_effects_can_be_switched_off() {
    assertThat(defaults.toggled(AudioChannel.MUSIC).music().on()).isFalse();
    assertThat(defaults.toggled(AudioChannel.EFFECTS).effects().on()).isFalse();
  }

  @Test
  void speech_stops_at_twenty_percent() {
    AudioSettings settings = defaults;
    for (int step = 0; step < 12; step++) {
      settings = settings.quieter(AudioChannel.SPEECH);
    }

    assertThat(settings.speech().level()).isEqualTo(new Volume(20));
  }

  @Test
  void music_goes_down_to_silence() {
    AudioSettings settings = defaults;
    for (int step = 0; step < 6; step++) {
      settings = settings.quieter(AudioChannel.MUSIC);
    }

    assertThat(settings.music()).isEqualTo(new ChannelSetting(true, Volume.SILENT));
  }

  @Test
  void changes_only_the_given_channel() {
    AudioSettings louder = defaults.louder(AudioChannel.MUSIC);

    assertThat(louder.music().level()).isEqualTo(new Volume(60));
    assertThat(louder.speech()).isEqualTo(defaults.speech());
    assertThat(louder.effects()).isEqualTo(defaults.effects());
  }
}
