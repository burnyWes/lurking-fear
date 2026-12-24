package lurkingfear.game.domain;

import java.util.Optional;

public record SoundCue(Sound sound, Optional<Position> source) {

  public static SoundCue at(Sound sound, Position source) {
    return new SoundCue(sound, Optional.of(source));
  }

  public static SoundCue atListener(Sound sound) {
    return new SoundCue(sound, Optional.empty());
  }

  public SoundCue withSound(Sound changed) {
    return new SoundCue(changed, source);
  }
}
