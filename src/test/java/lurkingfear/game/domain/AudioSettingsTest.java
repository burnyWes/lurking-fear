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
                defaults.music(),
                new ChannelSetting(false, Volume.FULL),
                defaults.effects(),
                defaults.speechRate()))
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
    assertThat(louder.speechRate()).isEqualTo(defaults.speechRate());
  }

  @Test
  void starts_with_the_normal_speech_rate() {
    assertThat(defaults.speechRate()).isEqualTo(SpeechRate.NORMAL);
  }

  @Test
  void speeds_up_and_slows_down_the_speech_only() {
    AudioSettings faster = defaults.faster();

    assertThat(faster.speechRate()).isEqualTo(new SpeechRate(110));
    assertThat(faster.speech()).isEqualTo(defaults.speech());
    assertThat(defaults.slower().speechRate()).isEqualTo(new SpeechRate(90));
  }

  @Test
  void keeps_the_speech_rate_when_a_volume_changes() {
    AudioSettings faster = defaults.faster();

    assertThat(faster.quieter(AudioChannel.SPEECH).speechRate()).isEqualTo(new SpeechRate(110));
    assertThat(faster.toggled(AudioChannel.MUSIC).speechRate()).isEqualTo(new SpeechRate(110));
  }

  @Test
  void resets_the_speech_rate_to_normal() {
    AudioSettings changed = defaults.faster().faster().louder(AudioChannel.MUSIC);

    AudioSettings reset = changed.withNormalSpeechRate();

    assertThat(reset.speechRate()).isEqualTo(SpeechRate.NORMAL);
    assertThat(reset.music()).isEqualTo(changed.music());
  }
}
