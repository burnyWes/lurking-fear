package lurkingfear.game.domain;

public record GameSettings(
    AudioSettings audio,
    boolean vibration,
    AimAssistSetting aimAssist,
    Mood mood,
    ColorScheme colors,
    DirectionStyle directions) {

  public static GameSettings defaults() {
    return new GameSettings(
        AudioSettings.defaults(),
        true,
        AimAssistSetting.defaults(),
        Mood.SCARY,
        ColorScheme.NORMAL,
        DirectionStyle.COMPASS);
  }

  public GameSettings withAudio(AudioSettings changed) {
    return new GameSettings(changed, vibration, aimAssist, mood, colors, directions);
  }

  public GameSettings withVibrationToggled() {
    return new GameSettings(audio, !vibration, aimAssist, mood, colors, directions);
  }

  public GameSettings withAimAssist(AimAssistSetting changed) {
    return new GameSettings(audio, vibration, changed, mood, colors, directions);
  }

  public GameSettings withMood(Mood changed) {
    return new GameSettings(audio, vibration, aimAssist, changed, colors, directions);
  }

  public GameSettings withColors(ColorScheme changed) {
    return new GameSettings(audio, vibration, aimAssist, mood, changed, directions);
  }

  public GameSettings withDirections(DirectionStyle changed) {
    return new GameSettings(audio, vibration, aimAssist, mood, colors, changed);
  }
}
