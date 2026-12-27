package lurkingfear.game.domain;

import java.util.Optional;

public record SoundCue(
    Sound sound,
    Optional<Position> source,
    Optional<Emitter> emitter,
    boolean muffled,
    Loudness loudness) {

  public static SoundCue at(Sound sound, Position source) {
    return new SoundCue(sound, Optional.of(source), Optional.empty(), false, Loudness.FULL);
  }

  public static SoundCue muffledAt(Sound sound, Position source) {
    return new SoundCue(sound, Optional.of(source), Optional.empty(), true, Loudness.FULL);
  }

  public static SoundCue atListener(Sound sound) {
    return new SoundCue(sound, Optional.empty(), Optional.empty(), false, Loudness.FULL);
  }

  public SoundCue withSound(Sound changed) {
    return new SoundCue(changed, source, emitter, muffled, loudness);
  }

  public SoundCue followedBy(Emitter moving) {
    return new SoundCue(sound, source, Optional.of(moving), muffled, loudness);
  }

  public SoundCue behindWall() {
    return new SoundCue(sound, source, emitter, true, loudness);
  }

  public SoundCue quieter(Loudness reduced) {
    return new SoundCue(sound, source, emitter, muffled, reduced);
  }

  public boolean isQuieterThanFull() {
    return loudness.fraction() < Loudness.FULL.fraction();
  }
}
