package lurkingfear.game.domain;

import java.util.Optional;

public record SpawnStage(Optional<Milliseconds> until, int places, int mostDogs) {

  public SpawnStage {
    if (places < 1) {
      throw new IllegalArgumentException("a stage needs room for at least one enemy");
    }
    if (mostDogs < 0 || mostDogs > places) {
      throw new IllegalArgumentException("the dogs must fit into the places of the stage");
    }
  }

  public boolean isInForceAt(Milliseconds playTime) {
    return until.filter(end -> !playTime.isShorterThan(end)).isEmpty();
  }

  public boolean hasRoomBeside(Headcount inPlay) {
    return inPlay.total() < places;
  }

  public boolean allowsAnotherDogBeside(Headcount inPlay) {
    return inPlay.dogs() < mostDogs;
  }
}
