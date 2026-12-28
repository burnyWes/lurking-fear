package lurkingfear.game.domain;

public record GameSettings(
    AudioSettings audio,
    boolean vibration,
    AimAssistSetting aimAssist,
    Mood mood,
    ColorScheme colors,
    DirectionStyle directions,
    TurnSpeed turnSpeed) {

  public static GameSettings defaults() {
    return new GameSettings(
        AudioSettings.defaults(),
        true,
        AimAssistSetting.defaults(),
        Mood.SCARY,
        ColorScheme.NORMAL,
        DirectionStyle.COMPASS,
        TurnSpeed.standard());
  }

  public GameSettings withAudio(AudioSettings changed) {
    return new GameSettings(changed, vibration, aimAssist, mood, colors, directions, turnSpeed);
  }

  public GameSettings withVibrationToggled() {
    return new GameSettings(audio, !vibration, aimAssist, mood, colors, directions, turnSpeed);
  }

  public GameSettings withAimAssist(AimAssistSetting changed) {
    return new GameSettings(audio, vibration, changed, mood, colors, directions, turnSpeed);
  }

  public GameSettings withMood(Mood changed) {
    return new GameSettings(audio, vibration, aimAssist, changed, colors, directions, turnSpeed);
  }

  public GameSettings withColors(ColorScheme changed) {
    return new GameSettings(audio, vibration, aimAssist, mood, changed, directions, turnSpeed);
  }

  public GameSettings withDirections(DirectionStyle changed) {
    return new GameSettings(audio, vibration, aimAssist, mood, colors, changed, turnSpeed);
  }

  public GameSettings withTurnSpeed(TurnSpeed changed) {
    return new GameSettings(audio, vibration, aimAssist, mood, colors, directions, changed);
  }
}
