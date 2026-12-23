package lurkingfear.game.domain;

public record GameSettings(AudioSettings audio, boolean vibration) {

  public static GameSettings defaults() {
    return new GameSettings(AudioSettings.defaults(), true);
  }

  public GameSettings withAudio(AudioSettings changed) {
    return new GameSettings(changed, vibration);
  }

  public GameSettings withVibrationToggled() {
    return new GameSettings(audio, !vibration);
  }
}
