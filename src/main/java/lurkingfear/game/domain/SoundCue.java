package lurkingfear.game.domain;

import java.util.Optional;

public record SoundCue(
    Sound sound,
    Optional<Position> source,
    Optional<Emitter> emitter,
    boolean muffled,
    Loudness loudness,
    Optional<Turn> side) {

  public static SoundCue at(Sound sound, Position source) {
    return new SoundCue(
        sound, Optional.of(source), Optional.empty(), false, Loudness.FULL, Optional.empty());
  }

  public static SoundCue muffledAt(Sound sound, Position source) {
    return new SoundCue(
        sound, Optional.of(source), Optional.empty(), true, Loudness.FULL, Optional.empty());
  }

  public static SoundCue atListener(Sound sound) {
    return new SoundCue(
        sound, Optional.empty(), Optional.empty(), false, Loudness.FULL, Optional.empty());
  }

  public static SoundCue hardTo(Sound sound, Turn side) {
    return new SoundCue(
        sound, Optional.empty(), Optional.empty(), false, Loudness.FULL, Optional.of(side));
  }

  public SoundCue withSound(Sound changed) {
    return new SoundCue(changed, source, emitter, muffled, loudness, side);
  }

  public SoundCue followedBy(Emitter moving) {
    return new SoundCue(sound, source, Optional.of(moving), muffled, loudness, side);
  }

  public SoundCue behindWall() {
    return new SoundCue(sound, source, emitter, true, loudness, side);
  }

  public SoundCue quieter(Loudness reduced) {
    return new SoundCue(sound, source, emitter, muffled, reduced, side);
  }

  public boolean isQuieterThanFull() {
    return loudness.fraction() < Loudness.FULL.fraction();
  }
}
