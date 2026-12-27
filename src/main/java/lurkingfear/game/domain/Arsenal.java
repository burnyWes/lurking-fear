package lurkingfear.game.domain;

import java.util.Optional;

public final class Arsenal {

  private static final Milliseconds SWITCH_DURATION = new Milliseconds(500);

  private final Firearm pistol;
  private final Firearm shotgun;
  private Firearm drawn;
  private Optional<Moment> switchDone = Optional.empty();

  public Arsenal(Loadout loadout) {
    pistol = new Firearm(WeaponKind.PISTOL, loadout.pistolRounds());
    shotgun = new Firearm(WeaponKind.SHOTGUN, loadout.shotgunRounds());
    drawn =
        switch (loadout.drawn()) {
          case PISTOL -> pistol;
          case SHOTGUN -> shotgun;
        };
  }

  public WeaponKind drawn() {
    return drawn.kind();
  }

  public WeaponStatus status(Moment now) {
    return new WeaponStatus(drawn.kind(), drawn.roundsInMagazine(now), drawn.isReloading(now));
  }

  public Loadout loadout(Moment now, PlayerHealth health) {
    return new Loadout(
        drawn.kind(), pistol.roundsOnceReloaded(now), shotgun.roundsOnceReloaded(now), health);
  }

  public WeaponKind switchWeapon(Moment now) {
    drawn.abortReload(now);
    drawn = drawn == pistol ? shotgun : pistol;
    switchDone = Optional.of(now.plus(SWITCH_DURATION));
    return drawn.kind();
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
    return drawn.reload(now);
  }

  private boolean isSwitching(Moment now) {
    return switchDone.filter(done -> !now.hasReached(done)).isPresent();
  }
}
