package lurkingfear.game.domain;

import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

public final class FindSpots {

  private static final char DRAWN_FLOOR = '0';
  private static final char DRAWN_WALL = ' ';
  private static final char DRAWN_SMALL = 's';
  private static final char DRAWN_MEDIUM = 'm';

  private final Map<FindSpotLetter, Set<Tile>> tiles;
  private final Map<FindSpotLetter, Optional<Find>> finds;

  private FindSpots(
      Map<FindSpotLetter, Set<Tile>> tiles, Map<FindSpotLetter, Optional<Find>> finds) {
    this.tiles = Map.copyOf(tiles);
    this.finds = Map.copyOf(finds);
  }

  public static FindSpots none() {
    return new FindSpots(Map.of(), Map.of());
  }

  public static FindSpots drawn(List<String> rowsFromTop, Arena arena, List<FindSpot> declared) {
    Map<FindSpotLetter, Set<Tile>> tiles = new HashMap<>();
    int rowCount = rowsFromTop.size();
    for (int line = 0; line < rowCount; line++) {
      String drawnRow = rowsFromTop.get(line);
      int row = rowCount - 1 - line;
      for (int column = 0; column < drawnRow.length(); column++) {
        char symbol = drawnRow.charAt(column);
        if (isPlainTile(symbol)) {
          continue;
        }
        FindSpotLetter letter =
            FindSpotLetter.drawnAs(symbol)
                .orElseThrow(() -> new IllegalArgumentException("unknown find symbol " + symbol));
        Tile tile = new Tile(column, row);
        if (!isObstacle(arena, tile)) {
          throw new IllegalArgumentException("a find spot must lie on an obstacle: " + symbol);
        }
        tiles.computeIfAbsent(letter, unused -> new LinkedHashSet<>()).add(tile);
      }
    }
    Map<FindSpotLetter, Optional<Find>> finds = new HashMap<>();
    for (FindSpot spot : declared) {
      if (finds.put(spot.letter(), spot.find()) != null) {
        throw new IllegalArgumentException("a find spot may be declared only once: " + spot);
      }
    }
    if (!finds.keySet().equals(tiles.keySet())) {
      throw new IllegalArgumentException(
          "the drawn find spots " + tiles.keySet() + " differ from the declared " + finds.keySet());
    }
    return new FindSpots(tiles, finds);
  }

  public Optional<FindSpotLetter> letterAt(Tile tile) {
    return tiles.entrySet().stream()
        .filter(spot -> spot.getValue().contains(tile))
        .map(Map.Entry::getKey)
        .findFirst();
  }

  public Set<Tile> tilesOf(FindSpotLetter letter) {
    return Set.copyOf(tiles.getOrDefault(letter, Set.of()));
  }

  public Optional<Find> findOf(FindSpotLetter letter) {
    return finds.getOrDefault(letter, Optional.empty());
  }

  public Set<FindSpotLetter> holdingFinds() {
    Set<FindSpotLetter> holding = new LinkedHashSet<>();
    finds.forEach((letter, find) -> find.ifPresent(unused -> holding.add(letter)));
    return holding;
  }

  private static boolean isPlainTile(char symbol) {
    return symbol == DRAWN_FLOOR
        || symbol == DRAWN_WALL
        || symbol == DRAWN_SMALL
        || symbol == DRAWN_MEDIUM;
  }

  private static boolean isObstacle(Arena arena, Tile tile) {
    return arena.obstacles().containsKey(tile);
  }

  @Override
  public boolean equals(Object other) {
    return other instanceof FindSpots spots
        && tiles.equals(spots.tiles)
        && finds.equals(spots.finds);
  }

  @Override
  public int hashCode() {
    return Objects.hash(tiles, finds);
  }

  @Override
  public String toString() {
    return "FindSpots" + finds;
  }
}
