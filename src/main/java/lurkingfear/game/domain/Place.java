package lurkingfear.game.domain;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

public sealed interface Place {

  record Room(Optional<RoomSize> size, List<Angle> passages) implements Place {

    public Room {
      Objects.requireNonNull(size);
      passages = List.copyOf(passages);
    }
  }

  record Passage(List<Angle> continuations) implements Place {

    public Passage {
      continuations = List.copyOf(continuations);
    }
  }
}
