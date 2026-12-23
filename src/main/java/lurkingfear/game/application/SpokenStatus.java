package lurkingfear.game.application;

import lurkingfear.game.domain.PlayerHealth;
import lurkingfear.game.domain.PlayerStatus;
import lurkingfear.game.domain.WeaponKind;
import lurkingfear.game.domain.WeaponStatus;

final class SpokenStatus {

  private SpokenStatus() {}

  static String of(PlayerStatus status) {
    return weapon(status.weapon()) + " " + health(status.health());
  }

  private static String nameOf(WeaponKind weapon) {
    return switch (weapon) {
      case PISTOL -> "Pistole";
      case SHOTGUN -> "Schrotflinte";
    };
  }

  private static String weapon(WeaponStatus weapon) {
    String magazine =
        weapon.reloading()
            ? "lädt nach"
            : weapon.roundsInMagazine() + " von " + weapon.kind().magazineCapacity() + " Schuss";
    return nameOf(weapon.kind()) + ", " + magazine + ".";
  }

  private static String health(PlayerHealth health) {
    return health.bitesLeft() + " von " + health.maximum() + " Leben.";
  }
}
