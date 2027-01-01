package lurkingfear.game.domain;

import java.util.Optional;

public record Reserve(boolean limited, int pistolRounds, int shotgunShells) {

  public Reserve {
    if (pistolRounds < 0 || shotgunShells < 0) {
      throw new IllegalArgumentException("a reserve cannot hold less than nothing");
    }
    if (!limited && (pistolRounds > 0 || shotgunShells > 0)) {
      throw new IllegalArgumentException("an unlimited reserve counts no rounds");
    }
  }

  public static Reserve unlimited() {
    return new Reserve(false, 0, 0);
  }

  public static Reserve limited(int pistolRounds, int shotgunShells) {
    return new Reserve(true, pistolRounds, shotgunShells);
  }

  public int takeable(WeaponKind weapon, int wanted) {
    return limited ? Math.min(wanted, countFor(weapon)) : wanted;
  }

  public Reserve without(WeaponKind weapon, int rounds) {
    if (!limited) {
      return this;
    }
    if (rounds > countFor(weapon)) {
      throw new IllegalArgumentException("the reserve holds fewer rounds than " + rounds);
    }
    return changedBy(weapon, -rounds);
  }

  public Reserve with(WeaponKind weapon, int rounds) {
    return limited ? changedBy(weapon, rounds) : this;
  }

  public Optional<Integer> shownFor(WeaponKind weapon) {
    return limited ? Optional.of(countFor(weapon)) : Optional.empty();
  }

  private int countFor(WeaponKind weapon) {
    return switch (weapon) {
      case PISTOL -> pistolRounds;
      case SHOTGUN -> shotgunShells;
    };
  }

  private Reserve changedBy(WeaponKind weapon, int rounds) {
    return switch (weapon) {
      case PISTOL -> limited(pistolRounds + rounds, shotgunShells);
      case SHOTGUN -> limited(pistolRounds, shotgunShells + rounds);
    };
  }
}
