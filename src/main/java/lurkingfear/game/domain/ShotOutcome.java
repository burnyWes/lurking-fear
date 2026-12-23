package lurkingfear.game.domain;

public enum ShotOutcome {
  MISS,
  HIT,
  CRITICAL;

  public boolean isHit() {
    return this != MISS;
  }
}
