package lurkingfear.game.domain;

public record Loadout(WeaponKind drawn, int pistolRounds, int shotgunRounds, PlayerHealth health) {

  public Loadout {
    requireFitting(pistolRounds, WeaponKind.PISTOL);
    requireFitting(shotgunRounds, WeaponKind.SHOTGUN);
    if (health.isDead()) {
      throw new IllegalArgumentException("the dead carry nothing into the next level");
    }
  }

  public static Loadout fresh() {
    return new Loadout(
        WeaponKind.PISTOL,
        WeaponKind.PISTOL.magazineCapacity(),
        WeaponKind.SHOTGUN.magazineCapacity(),
        PlayerHealth.full());
  }

  private static void requireFitting(int rounds, WeaponKind weapon) {
    if (rounds < 0 || rounds > weapon.magazineCapacity()) {
      throw new IllegalArgumentException(
          "the " + weapon + " magazine holds between 0 and " + weapon.magazineCapacity());
    }
  }
}
