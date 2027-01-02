package lurkingfear.game.domain;

public record WallHum(Position source, Nearness nearness, Barrier barrier) {

  public Loudness loudness() {
    return nearness.loudness();
  }
}
