package lurkingfear.game.application;

import lurkingfear.game.domain.Announcement;
import lurkingfear.game.domain.Mood;
import lurkingfear.game.domain.PlayerHealth;
import lurkingfear.game.domain.PlayerStatus;
import lurkingfear.game.domain.WeaponKind;
import lurkingfear.game.domain.WeaponStatus;

final class SpokenStatus {

  private SpokenStatus() {}

  static Announcement of(PlayerStatus status, Mood mood) {
    WeaponStatus weapon = status.weapon();
    return Announcement.of(
        nameOf(weapon.kind(), mood) + ",", magazine(weapon) + ".", health(status.health()));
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

  private static String magazine(WeaponStatus weapon) {
    return weapon.reloading()
        ? "lädt nach"
        : weapon.roundsInMagazine() + " von " + weapon.kind().magazineCapacity() + " Schuss";
  }

  private static String health(PlayerHealth health) {
    return health.bitesLeft() + " von " + health.maximum() + " Leben.";
  }
}
