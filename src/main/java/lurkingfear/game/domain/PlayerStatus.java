package lurkingfear.game.domain;

public record PlayerStatus(WeaponStatus weapon, PlayerHealth health, int medikits) {

  public PlayerStatus {
    if (medikits < 0) {
      throw new IllegalArgumentException("nobody carries less than no medikit");
    }
  }

  public PlayerStatus(WeaponStatus weapon, PlayerHealth health) {
    this(weapon, health, 0);
  }
}
