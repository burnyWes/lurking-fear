package lurkingfear.game.domain;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

public sealed interface Inspection {

  default List<SoundCue> pickupCues() {
    return List.of();
  }

  record Window(boolean broken) implements Inspection {}

  record Plain(Barrier barrier) implements Inspection {

    public Plain {
      if (barrier == Barrier.WALL) {
        throw new IllegalArgumentException("a wall is never inspected");
      }
    }
  }

  record Spot(FindSpotLetter letter, boolean emptiedBefore, Optional<Find> pickedUp)
      implements Inspection {

    public Spot {
      Objects.requireNonNull(letter);
      Objects.requireNonNull(pickedUp);
      if (emptiedBefore && pickedUp.isPresent()) {
        throw new IllegalArgumentException("an emptied spot gives nothing more");
      }
    }

    @Override
    public List<SoundCue> pickupCues() {
      return pickedUp.map(find -> SoundCue.atListener(find.kind().pickupSound())).stream().toList();
    }
  }
}
