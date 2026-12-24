package lurkingfear.game.domain;

import java.util.Optional;

public enum Mood {
  SCARY,
  CUTE;

  public Mood toggled() {
    return this == SCARY ? CUTE : SCARY;
  }

  public Optional<Music> musicFor(Music requested) {
    if (this == SCARY) {
      return Optional.of(requested);
    }
    return requested == Music.GAME_OVER ? Optional.empty() : Optional.of(Music.CUTE);
  }
}
