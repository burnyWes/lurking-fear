package lurkingfear.game.application;

import lurkingfear.game.domain.Mood;
import lurkingfear.game.domain.PlayerHealth;
import lurkingfear.game.domain.PlayerStatus;
import lurkingfear.game.domain.WeaponKind;
import lurkingfear.game.domain.WeaponStatus;

final class SpokenStatus {

  private SpokenStatus() {}

  static String of(PlayerStatus status, Mood mood) {
    return weapon(status.weapon(), mood) + " " + health(status.health());
  }

  private static String nameOf(WeaponKind weapon, Mood mood) {
    return switch (mood) {
      case SCARY ->
          switch (weapon) {
            case PISTOL -> "Pistole";
            case SHOTGUN -> "Schrotflinte";
          };
      case CUTE ->
          switch (weapon) {
            case PISTOL -> "Zauberstab";
            case SHOTGUN -> "Glitzerkanone";
          };
    };
  }

  private static String weapon(WeaponStatus weapon, Mood mood) {
    String magazine =
        weapon.reloading()
            ? "lädt nach"
            : weapon.roundsInMagazine() + " von " + weapon.kind().magazineCapacity() + " Schuss";
    return nameOf(weapon.kind(), mood) + ", " + magazine + ".";
  }

  private static String health(PlayerHealth health) {
    return health.bitesLeft() + " von " + health.maximum() + " Leben.";
  }
}
