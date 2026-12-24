package lurkingfear.game.domain;

public record GameSettings(AudioSettings audio, boolean vibration, boolean aimAssist, Mood mood) {

  public static GameSettings defaults() {
    return new GameSettings(AudioSettings.defaults(), true, false, Mood.SCARY);
  }

  public GameSettings withAudio(AudioSettings changed) {
    return new GameSettings(changed, vibration, aimAssist, mood);
  }

  public GameSettings withVibrationToggled() {
    return new GameSettings(audio, !vibration, aimAssist, mood);
  }

  public GameSettings withAimAssistToggled() {
    return new GameSettings(audio, vibration, !aimAssist, mood);
  }

  public GameSettings withMood(Mood changed) {
    return new GameSettings(audio, vibration, aimAssist, changed);
  }
}
