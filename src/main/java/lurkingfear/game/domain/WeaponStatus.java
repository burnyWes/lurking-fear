package lurkingfear.game.domain;

public record WeaponStatus(WeaponKind kind, int roundsInMagazine, boolean reloading) {

  public boolean isEmpty() {
    return roundsInMagazine == 0;
  }
}
