package lurkingfear.game.infrastructure.settings;

import static org.assertj.core.api.Assertions.assertThat;

import lurkingfear.game.domain.AudioChannel;
import lurkingfear.game.domain.AudioSettings;
import lurkingfear.game.domain.SpeechRate;
import org.junit.jupiter.api.Test;

class AudioSettingsFormatTest {

  @Test
  void writes_the_defaults_as_readable_text() {
    assertThat(AudioSettingsFormat.write(AudioSettings.defaults()))
        .isEqualTo("music=on:50;speech=100;effects=on:100;rate=100");
  }

  @Test
  void reads_what_it_wrote() {
    AudioSettings changed =
        AudioSettings.defaults()
            .toggled(AudioChannel.MUSIC)
            .quieter(AudioChannel.SPEECH)
            .quieter(AudioChannel.EFFECTS)
            .faster();

    assertThat(AudioSettingsFormat.read(AudioSettingsFormat.write(changed))).contains(changed);
  }

  @Test
  void keeps_the_volumes_of_text_saved_before_the_speech_rate() {
    AudioSettings read =
        AudioSettingsFormat.read("music=off:30;speech=80;effects=on:70").orElseThrow();

    assertThat(read.speechRate()).isEqualTo(SpeechRate.NORMAL);
    assertThat(read.music().on()).isFalse();
    assertThat(read.music().level().percent()).isEqualTo(30);
    assertThat(read.speech().level().percent()).isEqualTo(80);
    assertThat(read.effects().level().percent()).isEqualTo(70);
  }

  @Test
  void rejects_an_invalid_speech_rate() {
    assertThat(AudioSettingsFormat.read("music=on:50;speech=100;effects=on:100;rate=999"))
        .isEmpty();
    assertThat(AudioSettingsFormat.read("music=on:50;speech=100;effects=on:100;rate=abc"))
        .isEmpty();
    assertThat(AudioSettingsFormat.read("music=on:50;speech=100;effects=on:100;rate=15")).isEmpty();
  }

  @Test
  void rejects_invalid_text() {
    assertThat(AudioSettingsFormat.read("")).isEmpty();
    assertThat(AudioSettingsFormat.read("music=on:50;speech=100")).isEmpty();
    assertThat(AudioSettingsFormat.read("music=maybe:50;speech=100;effects=on:100")).isEmpty();
    assertThat(AudioSettingsFormat.read("music=on:55;speech=100;effects=on:100")).isEmpty();
    assertThat(AudioSettingsFormat.read("music=on:50;speech=10;effects=on:100")).isEmpty();
    assertThat(AudioSettingsFormat.read("music=on:50;speech=laut;effects=on:100")).isEmpty();
    assertThat(AudioSettingsFormat.read("music=on;speech=100;effects=on:100")).isEmpty();
  }
}
