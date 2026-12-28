package lurkingfear.game.infrastructure.settings;

import static org.assertj.core.api.Assertions.assertThat;

import lurkingfear.game.domain.AimAssistLevel;
import lurkingfear.game.domain.AimAssistSetting;
import lurkingfear.game.domain.AudioChannel;
import lurkingfear.game.domain.AudioSettings;
import lurkingfear.game.domain.ColorScheme;
import lurkingfear.game.domain.DirectionStyle;
import lurkingfear.game.domain.GameSettings;
import lurkingfear.game.domain.Mood;
import lurkingfear.game.domain.SpeechRate;
import lurkingfear.game.domain.TurnSpeed;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class SettingsFormatTest {

  @Test
  void writes_the_defaults_as_readable_text() {
    assertThat(SettingsFormat.write(GameSettings.defaults()))
        .isEqualTo(
            "music=on:50;speech=100;effects=on:100;rate=100;vibration=on;aimassist=off:critical;mood=scary"
                + ";colors=normal;directions=compass;turn=90");
  }

  @Test
  void reads_what_it_wrote() {
    GameSettings changed =
        new GameSettings(
            AudioSettings.defaults()
                .toggled(AudioChannel.MUSIC)
                .quieter(AudioChannel.SPEECH)
                .quieter(AudioChannel.EFFECTS)
                .faster(),
            false,
            new AimAssistSetting(true, AimAssistLevel.HIT),
            Mood.CUTE,
            ColorScheme.INVERTED,
            DirectionStyle.RELATIVE,
            TurnSpeed.standard());

    assertThat(SettingsFormat.read(SettingsFormat.write(changed))).contains(changed);
  }

  @Test
  void keeps_the_volumes_of_text_saved_before_the_speech_rate() {
    AudioSettings read =
        SettingsFormat.read("music=off:30;speech=80;effects=on:70").orElseThrow().audio();

    assertThat(read.speechRate()).isEqualTo(SpeechRate.NORMAL);
    assertThat(read.music().on()).isFalse();
    assertThat(read.music().level().percent()).isEqualTo(30);
    assertThat(read.speech().level().percent()).isEqualTo(80);
    assertThat(read.effects().level().percent()).isEqualTo(70);
  }

  @Test
  void switches_the_vibration_on_for_text_saved_before_it() {
    GameSettings read =
        SettingsFormat.read("music=on:50;speech=100;effects=on:100;rate=120").orElseThrow();

    assertThat(read.vibration()).isTrue();
    assertThat(read.audio().speechRate()).isEqualTo(new SpeechRate(120));
  }

  @Test
  void switches_the_aim_assist_off_for_text_saved_before_it() {
    GameSettings read =
        SettingsFormat.read("music=on:50;speech=100;effects=on:100;rate=100;vibration=off")
            .orElseThrow();

    assertThat(read.aimAssist()).isEqualTo(AimAssistSetting.defaults());
    assertThat(read.vibration()).isFalse();
  }

  @Test
  void reads_an_aim_assist_switched_on_before_its_levels_as_critical() {
    GameSettings read =
        SettingsFormat.read(
                "music=on:50;speech=100;effects=on:100;rate=100;vibration=on;aimassist=on")
            .orElseThrow();

    assertThat(read.aimAssist()).isEqualTo(new AimAssistSetting(true, AimAssistLevel.CRITICAL));
  }

  @Test
  void reads_an_aim_assist_switched_off_before_its_levels_as_critical() {
    GameSettings read =
        SettingsFormat.read(
                "music=on:50;speech=100;effects=on:100;rate=100;vibration=on;aimassist=off")
            .orElseThrow();

    assertThat(read.aimAssist()).isEqualTo(AimAssistSetting.defaults());
  }

  @ParameterizedTest
  @EnumSource(AimAssistLevel.class)
  void reads_every_aim_assist_level_it_wrote_switched_on_and_off(AimAssistLevel level) {
    for (boolean on : new boolean[] {true, false}) {
      GameSettings written = GameSettings.defaults().withAimAssist(new AimAssistSetting(on, level));

      assertThat(SettingsFormat.read(SettingsFormat.write(written))).contains(written);
    }
  }

  @Test
  void writes_the_aim_assist_with_its_level() {
    AimAssistSetting hitAndCritical = new AimAssistSetting(true, AimAssistLevel.HIT_AND_CRITICAL);

    assertThat(SettingsFormat.write(GameSettings.defaults().withAimAssist(hitAndCritical)))
        .contains(";aimassist=on:hitandcritical;");
  }

  @Test
  void rejects_an_unknown_aim_assist_level() {
    assertThat(SettingsFormat.read("music=on:50;speech=100;effects=on:100;aimassist=on:headshots"))
        .isEmpty();
    assertThat(SettingsFormat.read("music=on:50;speech=100;effects=on:100;aimassist=on:hit:hit"))
        .isEmpty();
  }

  @Test
  void writes_the_cute_mood() {
    assertThat(SettingsFormat.write(GameSettings.defaults().withMood(Mood.CUTE)))
        .contains(";mood=cute;");
  }

  @Test
  void keeps_the_mood_scary_for_text_saved_before_it() {
    GameSettings read =
        SettingsFormat.read(
                "music=on:50;speech=100;effects=on:100;rate=100;vibration=on;aimassist=on")
            .orElseThrow();

    assertThat(read.mood()).isEqualTo(Mood.SCARY);
  }

  @Test
  void keeps_the_colors_normal_for_text_saved_before_them() {
    GameSettings read =
        SettingsFormat.read(
                "music=on:50;speech=100;effects=on:100;rate=100;vibration=on;aimassist=on;mood=cute")
            .orElseThrow();

    assertThat(read.colors()).isEqualTo(ColorScheme.NORMAL);
    assertThat(read.mood()).isEqualTo(Mood.CUTE);
  }

  @Test
  void follows_the_compass_for_text_saved_before_the_directions() {
    GameSettings read =
        SettingsFormat.read(
                "music=on:50;speech=100;effects=on:100;rate=100;vibration=on;aimassist=on;mood=cute"
                    + ";colors=inverted")
            .orElseThrow();

    assertThat(read.directions()).isEqualTo(DirectionStyle.COMPASS);
    assertThat(read.colors()).isEqualTo(ColorScheme.INVERTED);
  }

  @Test
  void rejects_unknown_directions() {
    assertThat(SettingsFormat.read("music=on:50;speech=100;effects=on:100;directions=up"))
        .isEmpty();
  }

  @Test
  void rejects_unknown_colors() {
    assertThat(SettingsFormat.read("music=on:50;speech=100;effects=on:100;colors=pink")).isEmpty();
  }

  @Test
  void rejects_an_invalid_mood() {
    assertThat(SettingsFormat.read("music=on:50;speech=100;effects=on:100;mood=sweet")).isEmpty();
  }

  @Test
  void rejects_an_invalid_aim_assist() {
    assertThat(SettingsFormat.read("music=on:50;speech=100;effects=on:100;aimassist=maybe"))
        .isEmpty();
  }

  @Test
  void rejects_an_invalid_vibration() {
    assertThat(SettingsFormat.read("music=on:50;speech=100;effects=on:100;vibration=maybe"))
        .isEmpty();
  }

  @Test
  void rejects_an_invalid_speech_rate() {
    assertThat(SettingsFormat.read("music=on:50;speech=100;effects=on:100;rate=999")).isEmpty();
    assertThat(SettingsFormat.read("music=on:50;speech=100;effects=on:100;rate=abc")).isEmpty();
    assertThat(SettingsFormat.read("music=on:50;speech=100;effects=on:100;rate=15")).isEmpty();
  }

  @Test
  void rejects_invalid_text() {
    assertThat(SettingsFormat.read("")).isEmpty();
    assertThat(SettingsFormat.read("music=on:50;speech=100")).isEmpty();
    assertThat(SettingsFormat.read("music=maybe:50;speech=100;effects=on:100")).isEmpty();
    assertThat(SettingsFormat.read("music=on:55;speech=100;effects=on:100")).isEmpty();
    assertThat(SettingsFormat.read("music=on:50;speech=10;effects=on:100")).isEmpty();
    assertThat(SettingsFormat.read("music=on:50;speech=laut;effects=on:100")).isEmpty();
    assertThat(SettingsFormat.read("music=on;speech=100;effects=on:100")).isEmpty();
  }

  @Test
  void reads_the_turn_speed_it_wrote() {
    GameSettings faster = GameSettings.defaults().withTurnSpeed(new TurnSpeed(120));

    assertThat(SettingsFormat.read(SettingsFormat.write(faster))).contains(faster);
  }

  @Test
  void older_settings_without_turn_speed_turn_at_the_standard_speed() {
    assertThat(
            SettingsFormat.read("music=on:50;speech=100;effects=on:100").orElseThrow().turnSpeed())
        .isEqualTo(TurnSpeed.standard());
  }

  @Test
  void an_invalid_turn_speed_falls_back_to_the_standard() {
    assertThat(
            SettingsFormat.read("music=on:50;speech=100;effects=on:100;turn=100")
                .orElseThrow()
                .turnSpeed())
        .isEqualTo(TurnSpeed.standard());
  }
}
