package lurkingfear.game.domain;

public record AmbientSound(Fixture fixture, Sound loop, Loudness loudness, boolean muffled) {

  public AmbientSound(Fixture fixture, Loudness loudness, boolean muffled) {
    this(fixture, fixture.kind().loop().orElseThrow(), loudness, muffled);
  }
}
