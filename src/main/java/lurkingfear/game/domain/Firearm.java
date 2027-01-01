package lurkingfear.game.domain;

import java.util.Optional;

public final class Firearm {

  private final WeaponKind kind;
  private int roundsInMagazine;
  private int roundsBeingLoaded;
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
    return roundsInMagazine(now) + roundsBeingLoaded(now);
  }

  public int roundsBeingLoaded(Moment now) {
    return isReloading(now) ? roundsBeingLoaded : 0;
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
    return reload(now, Reserve.unlimited());
  }

  public ReloadAttempt reload(Moment now, Reserve reserve) {
    finishReloadIfDone(now);
    if (reloadDone.isPresent()) {
      return ReloadAttempt.ALREADY_RELOADING;
    }
    int missing = kind.magazineCapacity() - roundsInMagazine;
    if (missing == 0) {
      return ReloadAttempt.MAGAZINE_ALREADY_FULL;
    }
    int loadable = reserve.takeable(kind, missing);
    if (loadable == 0) {
      return ReloadAttempt.NO_RESERVE;
    }
    roundsBeingLoaded = loadable;
    reloadDone = Optional.of(now.plus(kind.reloadDuration()));
    return ReloadAttempt.STARTED;
  }

  public void abortReload(Moment now) {
    finishReloadIfDone(now);
    reloadDone = Optional.empty();
    roundsBeingLoaded = 0;
  }

  private boolean isCycling(Moment now) {
    return cycleDone.filter(done -> !now.hasReached(done)).isPresent();
  }

  private void finishReloadIfDone(Moment now) {
    if (reloadDone.filter(now::hasReached).isPresent()) {
      roundsInMagazine += roundsBeingLoaded;
      roundsBeingLoaded = 0;
      reloadDone = Optional.empty();
    }
  }
}
