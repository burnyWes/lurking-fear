package lurkingfear.game.domain;

import java.util.List;
import java.util.Optional;

public record RoundRules(
    Arena arena,
    Position player,
    SpawnPoint zombieSpawn,
    ZombieKind zombieKind,
    int mostZombiesAtOnce,
    Milliseconds shortestSpawnPause,
    Milliseconds longestSpawnPause,
    Optional<Integer> killsToClear) {

  private static final int TUTORIAL_MOST_ZOMBIES = 1;
  private static final Milliseconds TUTORIAL_SPAWN_PAUSE = new Milliseconds(5000);
  private static final int TUTORIAL_KILLS_TO_CLEAR = 5;
  private static final List<Integer> TUTORIAL_SPAWN_ROWS = List.of(2, 5, 10, 15, 19);
  private static final int ARCADE_MOST_ZOMBIES = 8;
  private static final Milliseconds ARCADE_SHORTEST_SPAWN_PAUSE = new Milliseconds(3000);
  private static final Milliseconds ARCADE_LONGEST_SPAWN_PAUSE = new Milliseconds(10_000);

  public RoundRules {
    if (mostZombiesAtOnce < 1) {
      throw new IllegalArgumentException("a round needs room for at least one zombie");
    }
    if (!shortestSpawnPause.isAtMost(longestSpawnPause)) {
      throw new IllegalArgumentException("the shortest spawn pause must not exceed the longest");
    }
    if (killsToClear.filter(kills -> kills < 1).isPresent()) {
      throw new IllegalArgumentException("clearing a round needs at least one kill");
    }
  }

  public static RoundRules tutorial() {
    Arena arena = Arena.tutorial();
    Tile playerTile = arena.bottomMiddle();
    List<Position> spawnSpots =
        TUTORIAL_SPAWN_ROWS.stream()
            .map(row -> arena.centerOf(new Tile(playerTile.column(), row)))
            .toList();
    return new RoundRules(
        arena,
        arena.centerOf(playerTile),
        new SpawnPoint.InSequence(spawnSpots),
        ZombieKind.tutorial(),
        TUTORIAL_MOST_ZOMBIES,
        TUTORIAL_SPAWN_PAUSE,
        TUTORIAL_SPAWN_PAUSE,
        Optional.of(TUTORIAL_KILLS_TO_CLEAR));
  }

  public static RoundRules arcade() {
    Arena arena = Arena.arcade();
    Position middle = arena.middle();
    return new RoundRules(
        arena,
        middle,
        new SpawnPoint.RandomEdge(arena, middle),
        ZombieKind.arcade(),
        ARCADE_MOST_ZOMBIES,
        ARCADE_SHORTEST_SPAWN_PAUSE,
        ARCADE_LONGEST_SPAWN_PAUSE,
        Optional.empty());
  }

  public boolean isClearedAfter(int zombiesKilled) {
    return killsToClear.filter(kills -> zombiesKilled >= kills).isPresent();
  }

  public boolean hasRoomBeside(int zombiesInPlay) {
    return zombiesInPlay < mostZombiesAtOnce;
  }

  public Milliseconds spawnPauseFrom(Randomness randomness) {
    return randomness.durationBetween(shortestSpawnPause, longestSpawnPause);
  }
}
