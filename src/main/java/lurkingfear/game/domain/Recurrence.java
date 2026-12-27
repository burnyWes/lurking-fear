package lurkingfear.game.domain;

import java.util.List;

public record Recurrence(
    List<Sound> sounds, Milliseconds shortestPause, Milliseconds longestPause) {

  public Recurrence {
    if (sounds.isEmpty()) {
      throw new IllegalArgumentException("a recurrence needs at least one sound");
    }
    sounds = List.copyOf(sounds);
  }

  public Milliseconds pauseFrom(Randomness randomness) {
    return randomness.durationBetween(shortestPause, longestPause);
  }

  public Sound soundFrom(Randomness randomness) {
    return randomness.oneOf(sounds);
  }
}
