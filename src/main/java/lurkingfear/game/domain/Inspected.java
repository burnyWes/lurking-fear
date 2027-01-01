package lurkingfear.game.domain;

import java.util.Objects;

public sealed interface Inspected {

  record Obstacle(Tile tile, Barrier barrier) implements Inspected {

    public Obstacle {
      Objects.requireNonNull(tile);
      if (barrier == Barrier.WALL) {
        throw new IllegalArgumentException("a wall is never inspected");
      }
    }
  }

  record Window(Fixture window) implements Inspected {

    public Window {
      if (window.kind() != FixtureKind.WINDOW) {
        throw new IllegalArgumentException("only a window is inspected in a wall: " + window);
      }
    }
  }
}
