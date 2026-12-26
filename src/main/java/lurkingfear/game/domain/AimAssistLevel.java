package lurkingfear.game.domain;

import java.util.List;
import java.util.Optional;

public enum AimAssistLevel {
  CRITICAL(List.of(Sound.AIM_CRITICAL_ON), List.of(Sound.AIM_CRITICAL_OFF)),
  HIT(List.of(Sound.AIM_HIT_ON), List.of(Sound.AIM_HIT_OFF)),
  HIT_AND_CRITICAL(
      List.of(Sound.AIM_HIT_ON, Sound.AIM_CRITICAL_ON),
      List.of(Sound.AIM_CRITICAL_OFF, Sound.AIM_HIT_OFF));

  private final List<Sound> entrySounds;
  private final List<Sound> exitSounds;

  AimAssistLevel(List<Sound> entrySounds, List<Sound> exitSounds) {
    this.entrySounds = entrySounds;
    this.exitSounds = exitSounds;
  }

  public Optional<AimAssistLevel> more() {
    int next = ordinal() + 1;
    return next < values().length ? Optional.of(values()[next]) : Optional.empty();
  }

  public Optional<AimAssistLevel> less() {
    int previous = ordinal() - 1;
    return previous >= 0 ? Optional.of(values()[previous]) : Optional.empty();
  }

  public boolean allows(Sound sound) {
    return entrySounds.contains(sound) || exitSounds.contains(sound);
  }

  public List<Sound> entrySounds() {
    return entrySounds;
  }

  public List<Sound> exitSounds() {
    return exitSounds;
  }
}
