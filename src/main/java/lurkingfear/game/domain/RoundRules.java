package lurkingfear.game.domain;

import java.util.List;
import java.util.Optional;

public record RoundRules(
    Arena arena,
    Position player,
    SpawnPoint enemySpawn,
    ZombieKind zombies,
    DogKind dogs,
    SpawnSchedule schedule,
    Optional<Integer> killsToClear) {

  private static final int TUTORIAL_MOST_ZOMBIES = 1;
  private static final Milliseconds TUTORIAL_SPAWN_PAUSE = new Milliseconds(5000);
  private static final int TUTORIAL_KILLS_TO_CLEAR = 5;
  private static final List<Integer> TUTORIAL_SPAWN_ROWS = List.of(2, 5, 10, 15, 19);

  public RoundRules {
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
        DogKind.arcade(),
        SpawnSchedule.only(
            EnemyKind.ZOMBIE, TUTORIAL_MOST_ZOMBIES, TUTORIAL_SPAWN_PAUSE, TUTORIAL_SPAWN_PAUSE),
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
        DogKind.arcade(),
        SpawnSchedule.arcade(),
        Optional.empty());
  }

  public boolean isClearedAfter(int enemiesKilled) {
    return killsToClear.filter(kills -> enemiesKilled >= kills).isPresent();
  }

  public EnemyBlueprint blueprintOf(EnemyKind kind) {
    return switch (kind) {
      case ZOMBIE -> zombies;
      case DOG -> dogs;
    };
  }
}
