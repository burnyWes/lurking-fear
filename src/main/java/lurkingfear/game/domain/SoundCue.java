package lurkingfear.game.domain;

import java.util.Optional;

public record SoundCue(Sound sound, Optional<Position> source, Optional<Emitter> emitter) {

  public static SoundCue at(Sound sound, Position source) {
    return new SoundCue(sound, Optional.of(source), Optional.empty());
  }

  public static SoundCue atListener(Sound sound) {
    return new SoundCue(sound, Optional.empty(), Optional.empty());
  }

  public SoundCue withSound(Sound changed) {
    return new SoundCue(changed, source, emitter);
  }

  public SoundCue followedBy(Emitter moving) {
    return new SoundCue(sound, source, Optional.of(moving));
  }
}
