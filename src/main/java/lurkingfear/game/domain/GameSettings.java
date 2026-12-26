package lurkingfear.game.domain;

public record GameSettings(
    AudioSettings audio,
    boolean vibration,
    AimAssistSetting aimAssist,
    Mood mood,
    ColorScheme colors) {

  public static GameSettings defaults() {
    return new GameSettings(
        AudioSettings.defaults(),
        true,
        AimAssistSetting.defaults(),
        Mood.SCARY,
        ColorScheme.NORMAL);
  }

  public GameSettings withAudio(AudioSettings changed) {
    return new GameSettings(changed, vibration, aimAssist, mood, colors);
  }

  public GameSettings withVibrationToggled() {
    return new GameSettings(audio, !vibration, aimAssist, mood, colors);
  }

  public GameSettings withAimAssist(AimAssistSetting changed) {
    return new GameSettings(audio, vibration, changed, mood, colors);
  }

  public GameSettings withMood(Mood changed) {
    return new GameSettings(audio, vibration, aimAssist, changed, colors);
  }

  public GameSettings withColors(ColorScheme changed) {
    return new GameSettings(audio, vibration, aimAssist, mood, changed);
  }
}
