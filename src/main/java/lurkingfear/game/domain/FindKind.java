package lurkingfear.game.domain;

public enum FindKind {
  PISTOL_ROUNDS(Sound.PICKUP_PISTOL_ROUNDS),
  SHOTGUN_SHELLS(Sound.PICKUP_SHOTGUN_SHELLS),
  MEDIKIT(Sound.PICKUP_MEDIKIT),
  SHOTGUN(Sound.PICKUP_SHOTGUN);

  private final Sound pickupSound;

  FindKind(Sound pickupSound) {
    this.pickupSound = pickupSound;
  }

  public Sound pickupSound() {
    return pickupSound;
  }
}
