package lurkingfear.game.domain;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

public record MapPicture(
    Set<Tile> floor,
    List<WallLine> walls,
    Optional<Tile> exit,
    Position player,
    Angle facing,
    MapView view) {

  public MapPicture {
    floor = Set.copyOf(floor);
    walls = List.copyOf(walls);
    Objects.requireNonNull(exit);
    Objects.requireNonNull(player);
    Objects.requireNonNull(facing);
    Objects.requireNonNull(view);
  }
}
