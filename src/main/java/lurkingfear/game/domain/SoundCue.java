package lurkingfear.game.domain;

import java.util.Optional;

public record SoundCue(Sound sound, Optional<Position> source, Milliseconds delay) {

  private static final Milliseconds AT_ONCE = new Milliseconds(0);

  public static SoundCue at(Sound sound, Position source) {
    return new SoundCue(sound, Optional.of(source), AT_ONCE);
  }

  public static SoundCue atListener(Sound sound) {
    return new SoundCue(sound, Optional.empty(), AT_ONCE);
  }

  public SoundCue delayedBy(Milliseconds delay) {
    return new SoundCue(sound, source, delay);
  }
}
