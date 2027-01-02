package lurkingfear.game.application;

import java.util.ArrayList;
import java.util.List;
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
    List<String> phrases = new ArrayList<>();
    phrases.add(nameOf(weapon.kind(), mood) + ",");
    weapon
        .reserve()
        .ifPresentOrElse(
            reserve -> {
              phrases.add(magazine(weapon) + ",");
              phrases.add(reserve + " im Vorrat.");
            },
            () -> phrases.add(magazine(weapon) + "."));
    phrases.add(status.invulnerable() ? "Unverwundbar." : health(status.health()));
    status
        .medikits()
        .filter(count -> count > 0)
        .map(SpokenStatus::medikits)
        .ifPresent(phrases::add);
    return new Announcement(phrases);
  }

  static Announcement onlyOneWeapon(Mood mood) {
    return new Announcement("Ich habe nur " + withArticle(WeaponKind.PISTOL, mood) + ".");
  }

  private static String withArticle(WeaponKind weapon, Mood mood) {
    return switch (mood) {
      case SCARY -> "die " + nameOf(weapon, mood);
      case CUTE -> "den " + nameOf(weapon, mood);
    };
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

  private static String medikits(int count) {
    return count == 1 ? "1 Medikit." : count + " Medikits.";
  }
}
