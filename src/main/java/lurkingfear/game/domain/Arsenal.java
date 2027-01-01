package lurkingfear.game.domain;

import java.util.Optional;

public final class Arsenal {

  private static final Milliseconds SWITCH_DURATION = new Milliseconds(500);

  private final Firearm pistol;
  private Firearm shotgun;
  private boolean carriesShotgun;
  private Reserve reserve;
  private Firearm drawn;
  private Optional<Moment> switchDone = Optional.empty();

  public Arsenal(Loadout loadout) {
    pistol = new Firearm(WeaponKind.PISTOL, loadout.pistolRounds());
    shotgun = new Firearm(WeaponKind.SHOTGUN, loadout.shotgunRounds());
    carriesShotgun = loadout.carriesShotgun();
    reserve = loadout.reserve();
    drawn =
        switch (loadout.drawn()) {
          case PISTOL -> pistol;
          case SHOTGUN -> shotgun;
        };
  }

  public WeaponKind drawn() {
    return drawn.kind();
  }

  public boolean hasSecondWeapon() {
    return carriesShotgun;
  }

  public WeaponStatus status(Moment now) {
    Optional<Integer> shownReserve =
        reserve.with(drawn.kind(), drawn.roundsBeingLoaded(now)).shownFor(drawn.kind());
    return new WeaponStatus(
        drawn.kind(), drawn.roundsInMagazine(now), drawn.isReloading(now), shownReserve);
  }

  public Loadout loadout(Moment now, PlayerHealth health, int medikits) {
    return new Loadout(
        drawn.kind(),
        pistol.roundsOnceReloaded(now),
        shotgun.roundsOnceReloaded(now),
        health,
        reserve,
        carriesShotgun,
        medikits);
  }

  public Optional<WeaponKind> switchWeapon(Moment now) {
    if (!carriesShotgun) {
      return Optional.empty();
    }
    reserve = reserve.with(drawn.kind(), drawn.roundsBeingLoaded(now));
    drawn.abortReload(now);
    drawn = drawn == pistol ? shotgun : pistol;
    switchDone = Optional.of(now.plus(SWITCH_DURATION));
    return Optional.of(drawn.kind());
  }

  public void stock(WeaponKind weapon, int rounds) {
    reserve = reserve.with(weapon, rounds);
  }

  public void armShotgun() {
    if (carriesShotgun) {
      stock(WeaponKind.SHOTGUN, WeaponKind.SHOTGUN.magazineCapacity());
      return;
    }
    carriesShotgun = true;
    shotgun = new Firearm(WeaponKind.SHOTGUN);
  }

  public TriggerPull pullTrigger(Moment now) {
    if (isSwitching(now)) {
      return TriggerPull.NOT_READY;
    }
    return drawn.pullTrigger(now);
  }

  public ReloadAttempt reload(Moment now) {
    if (isSwitching(now)) {
      return ReloadAttempt.NOT_READY;
    }
    ReloadAttempt attempt = drawn.reload(now, reserve);
    if (attempt == ReloadAttempt.STARTED) {
      reserve = reserve.without(drawn.kind(), drawn.roundsBeingLoaded(now));
    }
    return attempt;
  }

  private boolean isSwitching(Moment now) {
    return switchDone.filter(done -> !now.hasReached(done)).isPresent();
  }
}
