package lurkingfear.game.domain;

import java.util.Optional;

public enum FixtureKind {
  WINDOW(Optional.of(Sound.RAIN_ON_WINDOW), Optional.empty(), false),
  NEON_TUBE(
      Optional.of(Sound.NEON_HUM),
      Optional.of(
          new Recurrence(Sound.NEON_FLICKERS, new Milliseconds(4000), new Milliseconds(12_000))),
      true),
  DRIP(
      Optional.empty(),
      Optional.of(new Recurrence(Sound.DRIPS, new Milliseconds(1500), new Milliseconds(4000))),
      false);

  private final Optional<Sound> loop;
  private final Optional<Recurrence> recurrence;
  private final boolean hangsFromCeiling;

  FixtureKind(Optional<Sound> loop, Optional<Recurrence> recurrence, boolean hangsFromCeiling) {
    this.loop = loop;
    this.recurrence = recurrence;
    this.hangsFromCeiling = hangsFromCeiling;
  }

  public Optional<Sound> loop() {
    return loop;
  }

  public Optional<Recurrence> recurrence() {
    return recurrence;
  }

  public boolean hangsFromCeiling() {
    return hangsFromCeiling;
  }
}
