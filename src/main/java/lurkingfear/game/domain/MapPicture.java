package lurkingfear.game.domain;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

public record MapPicture(
    Set<Tile> floor,
    Set<Tile> obstacles,
    List<WallLine> walls,
    Optional<Tile> exit,
    Set<Tile> goal,
    Set<Tile> findAreas,
    Position player,
    Angle facing,
    MapView view) {

  public MapPicture {
    floor = Set.copyOf(floor);
    obstacles = Set.copyOf(obstacles);
    walls = List.copyOf(walls);
    Objects.requireNonNull(exit);
    goal = Set.copyOf(goal);
    findAreas = Set.copyOf(findAreas);
    Objects.requireNonNull(player);
    Objects.requireNonNull(facing);
    Objects.requireNonNull(view);
  }
}
