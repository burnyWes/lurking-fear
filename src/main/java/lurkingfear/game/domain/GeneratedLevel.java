package lurkingfear.game.domain;

import java.util.HashSet;
import java.util.List;

public record GeneratedLevel(
    Arena arena, Tile start, Tile exit, List<Tile> zombies, List<Room> rooms) {

  public GeneratedLevel {
    zombies = List.copyOf(zombies);
    rooms = List.copyOf(rooms);
    if (!arena.contains(start) || !arena.contains(exit)) {
      throw new IllegalArgumentException("start and exit must lie inside the arena");
    }
    if (start.equals(exit)) {
      throw new IllegalArgumentException("the exit must lie away from the start");
    }
    if (!zombies.stream().allMatch(arena::contains)) {
      throw new IllegalArgumentException("every zombie must lie inside the arena");
    }
    if (new HashSet<>(zombies).size() < zombies.size()) {
      throw new IllegalArgumentException("every zombie needs a tile of its own");
    }
    if (zombies.contains(start) || zombies.contains(exit)) {
      throw new IllegalArgumentException("no zombie may lie on the start or the exit");
    }
    if (!rooms.stream().flatMap(room -> room.tiles().stream()).allMatch(arena::contains)) {
      throw new IllegalArgumentException("every room must lie inside the arena");
    }
  }
}
