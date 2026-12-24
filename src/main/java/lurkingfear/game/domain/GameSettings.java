package lurkingfear.game.domain;

public record GameSettings(AudioSettings audio, boolean vibration, boolean aimAssist) {

  public static GameSettings defaults() {
    return new GameSettings(AudioSettings.defaults(), true, false);
  }

  public GameSettings withAudio(AudioSettings changed) {
    return new GameSettings(changed, vibration, aimAssist);
  }

  public GameSettings withVibrationToggled() {
    return new GameSettings(audio, !vibration, aimAssist);
  }

  public GameSettings withAimAssistToggled() {
    return new GameSettings(audio, vibration, !aimAssist);
  }
}
