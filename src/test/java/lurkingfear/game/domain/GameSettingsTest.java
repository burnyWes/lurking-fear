package lurkingfear.game.domain;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class GameSettingsTest {

  private static final AimAssistSetting HIT = new AimAssistSetting(true, AimAssistLevel.HIT);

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

    assertThat(changed)
        .isEqualTo(
            new GameSettings(
                slower,
                false,
                AimAssistSetting.defaults(),
                Mood.SCARY,
                ColorScheme.NORMAL,
                DirectionStyle.COMPASS,
                TurnSpeed.standard()));
  }

  @Test
  void the_aim_assist_is_off_by_default() {
    assertThat(GameSettings.defaults().aimAssist()).isEqualTo(AimAssistSetting.defaults());
  }

  @Test
  void changing_the_aim_assist_keeps_audio_and_vibration() {
    GameSettings changed = GameSettings.defaults().withAimAssist(HIT);

    assertThat(changed.aimAssist()).isEqualTo(HIT);
    assertThat(changed.audio()).isEqualTo(AudioSettings.defaults());
    assertThat(changed.vibration()).isTrue();
    assertThat(changed.withAimAssist(AimAssistSetting.defaults()))
        .isEqualTo(GameSettings.defaults());
  }

  @Test
  void changing_audio_or_vibration_keeps_the_aim_assist() {
    GameSettings aiming = GameSettings.defaults().withAimAssist(HIT);

    assertThat(aiming.withVibrationToggled().aimAssist()).isEqualTo(HIT);
    assertThat(aiming.withAudio(AudioSettings.defaults().slower()).aimAssist()).isEqualTo(HIT);
  }

  @Test
  void the_mood_is_scary_by_default() {
    assertThat(GameSettings.defaults().mood()).isEqualTo(Mood.SCARY);
  }

  @Test
  void changing_the_mood_keeps_everything_else() {
    GameSettings changed =
        GameSettings.defaults().withVibrationToggled().withAimAssist(HIT).withMood(Mood.CUTE);

    assertThat(changed)
        .isEqualTo(
            new GameSettings(
                AudioSettings.defaults(),
                false,
                HIT,
                Mood.CUTE,
                ColorScheme.NORMAL,
                DirectionStyle.COMPASS,
                TurnSpeed.standard()));
  }

  @Test
  void changing_audio_vibration_or_aim_assist_keeps_the_mood() {
    GameSettings cute = GameSettings.defaults().withMood(Mood.CUTE);

    assertThat(cute.withVibrationToggled().mood()).isEqualTo(Mood.CUTE);
    assertThat(cute.withAimAssist(HIT).mood()).isEqualTo(Mood.CUTE);
    assertThat(cute.withAudio(AudioSettings.defaults().slower()).mood()).isEqualTo(Mood.CUTE);
  }

  @Test
  void the_colors_are_normal_by_default() {
    assertThat(GameSettings.defaults().colors()).isEqualTo(ColorScheme.NORMAL);
  }

  @Test
  void changing_the_colors_keeps_everything_else() {
    GameSettings changed =
        GameSettings.defaults()
            .withVibrationToggled()
            .withAimAssist(HIT)
            .withMood(Mood.CUTE)
            .withColors(ColorScheme.INVERTED);

    assertThat(changed)
        .isEqualTo(
            new GameSettings(
                AudioSettings.defaults(),
                false,
                HIT,
                Mood.CUTE,
                ColorScheme.INVERTED,
                DirectionStyle.COMPASS,
                TurnSpeed.standard()));
  }

  @Test
  void the_directions_follow_the_compass_by_default() {
    assertThat(GameSettings.defaults().directions()).isEqualTo(DirectionStyle.COMPASS);
  }

  @Test
  void changing_the_directions_keeps_everything_else_and_everything_else_keeps_them() {
    GameSettings relative =
        GameSettings.defaults()
            .withColors(ColorScheme.INVERTED)
            .withDirections(DirectionStyle.RELATIVE);

    assertThat(relative.colors()).isEqualTo(ColorScheme.INVERTED);
    assertThat(relative.withMood(Mood.CUTE).directions()).isEqualTo(DirectionStyle.RELATIVE);
    assertThat(relative.withVibrationToggled().directions()).isEqualTo(DirectionStyle.RELATIVE);
    assertThat(relative.withAimAssist(HIT).directions()).isEqualTo(DirectionStyle.RELATIVE);
    assertThat(relative.withColors(ColorScheme.NORMAL).directions())
        .isEqualTo(DirectionStyle.RELATIVE);
    assertThat(relative.withAudio(AudioSettings.defaults().slower()).directions())
        .isEqualTo(DirectionStyle.RELATIVE);
  }

  @Test
  void changing_anything_else_keeps_the_colors() {
    GameSettings inverted = GameSettings.defaults().withColors(ColorScheme.INVERTED);

    assertThat(inverted.withMood(Mood.CUTE).colors()).isEqualTo(ColorScheme.INVERTED);
    assertThat(inverted.withVibrationToggled().colors()).isEqualTo(ColorScheme.INVERTED);
    assertThat(inverted.withAimAssist(HIT).colors()).isEqualTo(ColorScheme.INVERTED);
    assertThat(inverted.withAudio(AudioSettings.defaults().slower()).colors())
        .isEqualTo(ColorScheme.INVERTED);
  }

  @Test
  void the_turn_speed_starts_at_ninety_and_changes_alone() {
    GameSettings faster = GameSettings.defaults().withTurnSpeed(new TurnSpeed(120));

    assertThat(GameSettings.defaults().turnSpeed()).isEqualTo(TurnSpeed.standard());
    assertThat(faster).isEqualTo(GameSettings.defaults().withTurnSpeed(new TurnSpeed(120)));
    assertThat(faster.withTurnSpeed(TurnSpeed.standard())).isEqualTo(GameSettings.defaults());
    assertThat(faster.withMood(Mood.CUTE).turnSpeed()).isEqualTo(new TurnSpeed(120));
  }
}
