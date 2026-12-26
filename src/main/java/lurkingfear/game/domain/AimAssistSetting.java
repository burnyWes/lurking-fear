package lurkingfear.game.domain;

public record AimAssistSetting(boolean on, AimAssistLevel level) {

  public static AimAssistSetting defaults() {
    return new AimAssistSetting(false, AimAssistLevel.CRITICAL);
  }

  public AimAssistSetting more() {
    if (!on) {
      return new AimAssistSetting(true, AimAssistLevel.CRITICAL);
    }
    return level.more().map(next -> new AimAssistSetting(true, next)).orElse(this);
  }

  public AimAssistSetting less() {
    return level
        .less()
        .filter(previous -> on)
        .map(previous -> new AimAssistSetting(true, previous))
        .orElse(new AimAssistSetting(false, level));
  }

  public AimAssistSetting toggled() {
    return new AimAssistSetting(!on, level);
  }

  public boolean allows(Sound sound) {
    return !sound.isAimAssist() || (on && level.allows(sound));
  }
}
