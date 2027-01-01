package lurkingfear.game.domain;

import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

public final class FindArea {

  private static final int STEPS_BEYOND_THE_FIRST = 1;
  private static final int[][] STRAIGHT_STEPS = {{0, 1}, {1, 0}, {0, -1}, {-1, 0}};

  private FindArea() {}

  public static Set<Tile> around(Arena arena, Set<Tile> spotTiles) {
    Set<Tile> beside = floorBeside(arena, spotTiles);
    Optional<Set<Tile>> room =
        spotAndBeside(spotTiles, beside).stream()
            .map(arena::roomAround)
            .flatMap(Optional::stream)
            .findFirst();
    if (room.isPresent()) {
      return room.get();
    }
    Set<Tile> area = new HashSet<>(spotTiles);
    for (Tile first : beside) {
      arena
          .walkingDistancesFrom(first)
          .forEach((tile, steps) -> {
            if (steps <= STEPS_BEYOND_THE_FIRST) {
              area.add(tile);
            }
          });
    }
    return Set.copyOf(area);
  }

  private static Set<Tile> spotAndBeside(Set<Tile> spotTiles, Set<Tile> beside) {
    Set<Tile> tiles = new HashSet<>(spotTiles);
    tiles.addAll(beside);
    return tiles;
  }

  private static Set<Tile> floorBeside(Arena arena, Set<Tile> spotTiles) {
    Set<Tile> beside = new HashSet<>();
    for (Tile spot : spotTiles) {
      for (int[] step : STRAIGHT_STEPS) {
        int column = spot.column() + step[0];
        int row = spot.row() + step[1];
        if (column >= 0 && row >= 0 && arena.contains(new Tile(column, row))) {
          beside.add(new Tile(column, row));
        }
      }
    }
    return beside;
  }
}
