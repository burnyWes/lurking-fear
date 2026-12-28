package lurkingfear.game.domain;

import java.util.Objects;

public record WallLine(Position from, Position to) {

  public WallLine {
    Objects.requireNonNull(from);
    Objects.requireNonNull(to);
  }
}
