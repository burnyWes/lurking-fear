package lurkingfear.game.domain;

import java.util.Optional;

public final class VibrationMotor {

  private boolean switchedOn = true;
  private Optional<Vibration> running = Optional.empty();
  private Moment runningUntil = new Moment(0);

  public void switchTo(boolean on) {
    switchedOn = on;
  }

  public Optional<Vibration> accompany(Sound sound, Moment now) {
    if (!switchedOn) {
      return Optional.empty();
    }
    Optional<Vibration> started =
        Vibration.accompanying(sound).filter(vibration -> !isDrownedOut(vibration, now));
    started.ifPresent(vibration -> {
      running = Optional.of(vibration);
      runningUntil = now.plus(vibration.duration());
    });
    return started;
  }

  private boolean isDrownedOut(Vibration vibration, Moment now) {
    boolean stillRunning = !now.hasReached(runningUntil);
    return stillRunning
        && running.filter(current -> current.isAtLeastAsStrongAs(vibration)).isPresent();
  }
}
