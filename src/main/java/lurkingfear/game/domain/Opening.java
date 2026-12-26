package lurkingfear.game.domain;

import java.util.Optional;

public record Opening(int places, Milliseconds latestEnd) {

  private static final int NO_DOGS = 0;

  public Opening {
    if (places < 1) {
      throw new IllegalArgumentException("the opening needs room for at least one enemy");
    }
  }

  public boolean isInForceAt(Milliseconds playTime, Kills kills) {
    return kills.total() == 0 && playTime.isShorterThan(latestEnd);
  }

  public SpawnStage asStage() {
    return new SpawnStage(Optional.of(latestEnd), places, NO_DOGS);
  }
}
