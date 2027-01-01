package lurkingfear.game.domain;

import java.util.Objects;

public record Loadout(
    WeaponKind drawn,
    int pistolRounds,
    int shotgunRounds,
    PlayerHealth health,
    Reserve reserve,
    boolean carriesShotgun,
    int medikits) {

  public Loadout {
    requireFitting(pistolRounds, WeaponKind.PISTOL);
    requireFitting(shotgunRounds, WeaponKind.SHOTGUN);
    Objects.requireNonNull(reserve);
    if (health.isDead()) {
      throw new IllegalArgumentException("the dead carry nothing into the next level");
    }
    if (drawn == WeaponKind.SHOTGUN && !carriesShotgun) {
      throw new IllegalArgumentException("only a carried shotgun can be drawn");
    }
    if (medikits < 0) {
      throw new IllegalArgumentException("nobody carries less than no medikit");
    }
  }

  public Loadout(WeaponKind drawn, int pistolRounds, int shotgunRounds, PlayerHealth health) {
    this(drawn, pistolRounds, shotgunRounds, health, Reserve.unlimited(), true, 0);
  }

  public static Loadout fresh() {
    return new Loadout(
        WeaponKind.PISTOL,
        WeaponKind.PISTOL.magazineCapacity(),
        WeaponKind.SHOTGUN.magazineCapacity(),
        PlayerHealth.full());
  }

  public static Loadout storyStart() {
    return withAPistolOnly(Reserve.limited(0, 0), 0);
  }

  public static Loadout withAPistolOnly(Reserve reserve, int medikits) {
    return new Loadout(
        WeaponKind.PISTOL,
        WeaponKind.PISTOL.magazineCapacity(),
        0,
        PlayerHealth.full(),
        reserve,
        false,
        medikits);
  }

  private static void requireFitting(int rounds, WeaponKind weapon) {
    if (rounds < 0 || rounds > weapon.magazineCapacity()) {
      throw new IllegalArgumentException(
          "the " + weapon + " magazine holds between 0 and " + weapon.magazineCapacity());
    }
  }
}
