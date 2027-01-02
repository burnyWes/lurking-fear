package lurkingfear.game.domain;

import java.util.Objects;
import java.util.Optional;

public record PlayerStatus(
    WeaponStatus weapon, PlayerHealth health, Optional<Integer> medikits, boolean invulnerable) {

  public PlayerStatus {
    Objects.requireNonNull(weapon);
    Objects.requireNonNull(health);
    if (medikits.filter(count -> count < 0).isPresent()) {
      throw new IllegalArgumentException("nobody carries less than no medikit");
    }
  }

  public PlayerStatus(WeaponStatus weapon, PlayerHealth health, Optional<Integer> medikits) {
    this(weapon, health, medikits, false);
  }

  public PlayerStatus(WeaponStatus weapon, PlayerHealth health) {
    this(weapon, health, Optional.empty());
  }

  public PlayerStatus(WeaponStatus weapon, PlayerHealth health, int medikits) {
    this(weapon, health, Optional.of(medikits));
  }
}
