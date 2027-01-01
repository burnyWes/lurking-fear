package lurkingfear.game.domain;

import java.util.Objects;
import java.util.Optional;

public record WeaponStatus(
    WeaponKind kind, int roundsInMagazine, boolean reloading, Optional<Integer> reserve) {

  public WeaponStatus {
    Objects.requireNonNull(kind);
    Objects.requireNonNull(reserve);
  }

  public WeaponStatus(WeaponKind kind, int roundsInMagazine, boolean reloading) {
    this(kind, roundsInMagazine, reloading, Optional.empty());
  }

  public boolean isEmpty() {
    return roundsInMagazine == 0;
  }

  public boolean isExhausted() {
    return isEmpty() && !reloading && reserve.equals(Optional.of(0));
  }
}
