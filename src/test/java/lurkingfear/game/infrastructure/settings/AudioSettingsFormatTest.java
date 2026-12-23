package lurkingfear.game.infrastructure.settings;

import static org.assertj.core.api.Assertions.assertThat;

import lurkingfear.game.domain.AudioChannel;
import lurkingfear.game.domain.AudioSettings;
import org.junit.jupiter.api.Test;

class AudioSettingsFormatTest {

  @Test
  void writes_the_defaults_as_readable_text() {
    assertThat(AudioSettingsFormat.write(AudioSettings.defaults()))
        .isEqualTo("music=on:50;speech=100;effects=on:100");
  }

  @Test
  void reads_what_it_wrote() {
    AudioSettings changed =
        AudioSettings.defaults()
            .toggled(AudioChannel.MUSIC)
            .quieter(AudioChannel.SPEECH)
            .quieter(AudioChannel.EFFECTS);

    assertThat(AudioSettingsFormat.read(AudioSettingsFormat.write(changed))).contains(changed);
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
