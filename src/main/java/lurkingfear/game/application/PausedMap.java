package lurkingfear.game.application;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import lurkingfear.game.domain.Angle;
import lurkingfear.game.domain.DirectionStyle;
import lurkingfear.game.domain.ExploredMap;
import lurkingfear.game.domain.MapPicture;
import lurkingfear.game.domain.MapView;
import lurkingfear.game.domain.Position;
import lurkingfear.game.domain.Surroundings;
import lurkingfear.game.domain.Tile;

record PausedMap(
    ExploredMap map,
    Position player,
    Angle facing,
    Set<Tile> goal,
    Optional<List<Set<Tile>>> findAreas) {

  PausedMap {
    Objects.requireNonNull(map);
    Objects.requireNonNull(player);
    Objects.requireNonNull(facing);
    goal = Set.copyOf(goal);
    findAreas = findAreas.map(List::copyOf);
  }

  PausedMap(ExploredMap map, Position player, Angle facing, Set<Tile> goal) {
    this(map, player, facing, goal, Optional.empty());
  }

  MapPicture pictureThrough(MapView view) {
    return map.picture(player, facing, view, goal, findAreas.orElse(List.of()));
  }

  Surroundings surroundingsFor(DirectionStyle style) {
    return map.surroundingsOf(player, facing, style, goal, findAreas.orElse(List.of()));
  }

  Optional<Integer> revealedFindAreas() {
    return findAreas.map(areas -> map.revealedOf(areas).size());
  }
}
