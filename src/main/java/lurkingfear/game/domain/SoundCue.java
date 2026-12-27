package lurkingfear.game.domain;

import java.util.Optional;

public record SoundCue(
    Sound sound, Optional<Position> source, Optional<Emitter> emitter, boolean muffled) {

  public static SoundCue at(Sound sound, Position source) {
    return new SoundCue(sound, Optional.of(source), Optional.empty(), false);
  }

  public static SoundCue muffledAt(Sound sound, Position source) {
    return new SoundCue(sound, Optional.of(source), Optional.empty(), true);
  }

  public static SoundCue atListener(Sound sound) {
    return new SoundCue(sound, Optional.empty(), Optional.empty(), false);
  }

  public SoundCue withSound(Sound changed) {
    return new SoundCue(changed, source, emitter, muffled);
  }

  public SoundCue followedBy(Emitter moving) {
    return new SoundCue(sound, source, Optional.of(moving), muffled);
  }

  public SoundCue behindWall() {
    return new SoundCue(sound, source, emitter, true);
  }
}
