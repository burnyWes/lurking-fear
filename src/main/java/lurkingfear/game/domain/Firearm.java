package lurkingfear.game.domain;

import java.util.Optional;

public final class Firearm {

  private final WeaponKind kind;
  private int roundsInMagazine;
  private Optional<Moment> reloadDone = Optional.empty();
  private Optional<Moment> cycleDone = Optional.empty();

  public Firearm(WeaponKind kind) {
    this(kind, kind.magazineCapacity());
  }

  public Firearm(WeaponKind kind, int roundsInMagazine) {
    if (roundsInMagazine < 0 || roundsInMagazine > kind.magazineCapacity()) {
      throw new IllegalArgumentException("the magazine cannot hold " + roundsInMagazine);
    }
    this.kind = kind;
    this.roundsInMagazine = roundsInMagazine;
  }

  public WeaponKind kind() {
    return kind;
  }

  public int roundsInMagazine(Moment now) {
    finishReloadIfDone(now);
    return roundsInMagazine;
  }

  public int roundsOnceReloaded(Moment now) {
    return isReloading(now) ? kind.magazineCapacity() : roundsInMagazine;
  }

  public boolean isReloading(Moment now) {
    finishReloadIfDone(now);
    return reloadDone.isPresent();
  }

  public TriggerPull pullTrigger(Moment now) {
    finishReloadIfDone(now);
    if (reloadDone.isPresent()) {
      return TriggerPull.BLOCKED_BY_RELOAD;
    }
    if (isCycling(now)) {
      return TriggerPull.NOT_READY;
    }
    if (roundsInMagazine == 0) {
      return TriggerPull.CLICKED_EMPTY;
    }
    roundsInMagazine--;
    cycleDone = Optional.of(now.plus(kind.cycleTime()));
    return TriggerPull.FIRED;
  }

  public ReloadAttempt reload(Moment now) {
    finishReloadIfDone(now);
    if (reloadDone.isPresent()) {
      return ReloadAttempt.ALREADY_RELOADING;
    }
    if (roundsInMagazine == kind.magazineCapacity()) {
      return ReloadAttempt.MAGAZINE_ALREADY_FULL;
    }
    reloadDone = Optional.of(now.plus(kind.reloadDuration()));
    return ReloadAttempt.STARTED;
  }

  public void abortReload(Moment now) {
    finishReloadIfDone(now);
    reloadDone = Optional.empty();
  }

  private boolean isCycling(Moment now) {
    return cycleDone.filter(done -> !now.hasReached(done)).isPresent();
  }

  private void finishReloadIfDone(Moment now) {
    if (reloadDone.filter(now::hasReached).isPresent()) {
      roundsInMagazine = kind.magazineCapacity();
      reloadDone = Optional.empty();
    }
  }
}
