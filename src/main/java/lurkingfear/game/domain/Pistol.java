package lurkingfear.game.domain;

import java.util.Optional;

public final class Pistol {

  private static final int MAGAZINE_CAPACITY = 15;
  private static final Milliseconds RELOAD_DURATION = new Milliseconds(3100);
  private static final Speed MUZZLE_VELOCITY = new Speed(20);

  private int roundsInMagazine = MAGAZINE_CAPACITY;
  private Optional<Moment> reloadDone = Optional.empty();

  public Speed muzzleVelocity() {
    return MUZZLE_VELOCITY;
  }

  public TriggerPull pullTrigger(Moment now) {
    finishReloadIfDone(now);
    if (reloadDone.isPresent()) {
      return TriggerPull.BLOCKED_BY_RELOAD;
    }
    if (roundsInMagazine == 0) {
      return TriggerPull.CLICKED_EMPTY;
    }
    roundsInMagazine--;
    return TriggerPull.FIRED;
  }

  public ReloadAttempt reload(Moment now) {
    finishReloadIfDone(now);
    if (reloadDone.isPresent()) {
      return ReloadAttempt.ALREADY_RELOADING;
    }
    if (roundsInMagazine == MAGAZINE_CAPACITY) {
      return ReloadAttempt.MAGAZINE_ALREADY_FULL;
    }
    reloadDone = Optional.of(now.plus(RELOAD_DURATION));
    return ReloadAttempt.STARTED;
  }

  private void finishReloadIfDone(Moment now) {
    if (reloadDone.filter(now::hasReached).isPresent()) {
      roundsInMagazine = MAGAZINE_CAPACITY;
      reloadDone = Optional.empty();
    }
  }
}
