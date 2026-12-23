package lurkingfear.game.domain;

import java.util.Optional;

public final class Arsenal {

  private static final Milliseconds SWITCH_DURATION = new Milliseconds(500);

  private final Firearm pistol = new Firearm(WeaponKind.PISTOL);
  private final Firearm shotgun = new Firearm(WeaponKind.SHOTGUN);
  private Firearm drawn = pistol;
  private Optional<Moment> switchDone = Optional.empty();

  public WeaponKind drawn() {
    return drawn.kind();
  }

  public WeaponStatus status(Moment now) {
    return new WeaponStatus(drawn.kind(), drawn.roundsInMagazine(now), drawn.isReloading(now));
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
