package lurkingfear.game.domain;

import java.util.Optional;

public final class RoundTime {

  private final Moment start;
  private Milliseconds paused = new Milliseconds(0);
  private Optional<Moment> pausedSince = Optional.empty();

  private RoundTime(Moment start) {
    this.start = start;
  }

  public static RoundTime startingAt(Moment start) {
    return new RoundTime(start);
  }

  public Moment at(Moment now) {
    Moment lastRunning = pausedSince.orElse(now);
    return start.plus(lastRunning.since(start).minus(paused));
  }

  public void pause(Moment now) {
    if (pausedSince.isEmpty()) {
      pausedSince = Optional.of(now);
    }
  }

  public void resume(Moment now) {
    pausedSince.ifPresent(since -> paused = paused.plus(now.since(since)));
    pausedSince = Optional.empty();
  }

  public boolean isPaused() {
    return pausedSince.isPresent();
  }
}
