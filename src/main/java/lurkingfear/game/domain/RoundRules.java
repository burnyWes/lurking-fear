package lurkingfear.game.domain;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public record RoundRules(
    Arena arena,
    Position player,
    SpawnPoint enemySpawn,
    ZombieKind zombies,
    DogKind dogs,
    SpawnSchedule schedule,
    Optional<Integer> killsToClear,
    Optional<Integer> mostEnemiesInAll,
    Optional<Speed> walkingPace,
    Optional<Tile> exit,
    Optional<Tile> safe,
    List<EnemyPlacement> placements) {

  private static final int TUTORIAL_MOST_ZOMBIES = 1;
  private static final Milliseconds TUTORIAL_SPAWN_PAUSE = new Milliseconds(5000);
  private static final int TUTORIAL_KILLS_TO_CLEAR = 5;
  private static final List<Integer> TUTORIAL_SPAWN_ROWS = List.of(2, 5, 10, 15, 19);
  private static final Milliseconds STORY_SPAWN_PAUSE = new Milliseconds(0);
  private static final Speed STORY_WALKING_PACE = new Speed(1);

  public RoundRules {
    placements = List.copyOf(placements);
    if (killsToClear.filter(kills -> kills < 1).isPresent()) {
      throw new IllegalArgumentException("clearing a round needs at least one kill");
    }
    if (mostEnemiesInAll.filter(most -> most < 0).isPresent()) {
      throw new IllegalArgumentException("the number of enemies must not be negative");
    }
    if (exit.filter(tile -> !arena.contains(tile)).isPresent()) {
      throw new IllegalArgumentException("the exit must lie inside the arena");
    }
    if (safe.filter(tile -> !arena.contains(tile)).isPresent()) {
      throw new IllegalArgumentException("the safe must lie inside the arena");
    }
  }

  public RoundRules(
      Arena arena,
      Position player,
      SpawnPoint enemySpawn,
      ZombieKind zombies,
      DogKind dogs,
      SpawnSchedule schedule,
      Optional<Integer> killsToClear,
      Optional<Integer> mostEnemiesInAll,
      Optional<Speed> walkingPace,
      Optional<Tile> exit,
      List<EnemyPlacement> placements) {
    this(
        arena,
        player,
        enemySpawn,
        zombies,
        dogs,
        schedule,
        killsToClear,
        mostEnemiesInAll,
        walkingPace,
        exit,
        Optional.empty(),
        placements);
  }

  public RoundRules(
      Arena arena,
      Position player,
      SpawnPoint enemySpawn,
      ZombieKind zombies,
      DogKind dogs,
      SpawnSchedule schedule,
      Optional<Integer> killsToClear,
      Optional<Integer> mostEnemiesInAll,
      Optional<Speed> walkingPace,
      Optional<Tile> exit) {
    this(
        arena,
        player,
        enemySpawn,
        zombies,
        dogs,
        schedule,
        killsToClear,
        mostEnemiesInAll,
        walkingPace,
        exit,
        List.of());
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
        Optional.of(TUTORIAL_KILLS_TO_CLEAR),
        Optional.empty(),
        Optional.empty(),
        Optional.empty());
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
        Optional.empty(),
        Optional.empty(),
        Optional.empty(),
        Optional.empty());
  }

  public static RoundRules story(StoryLevel level) {
    Arena arena = level.arena();
    return walkingToTheExit(
        arena,
        arena.tileMarked(TileMark.PLAYER),
        arena.tilesMarked(TileMark.ZOMBIE),
        List.of(),
        arena.tileMarked(TileMark.EXIT),
        arena.tilesMarked(TileMark.SAFE).stream().findFirst());
  }

  public static RoundRules random(GeneratedLevel level) {
    return walkingToTheExit(
        level.arena(),
        level.start(),
        level.zombies(),
        level.dogs(),
        level.exit(),
        Optional.empty());
  }

  private static RoundRules walkingToTheExit(
      Arena arena,
      Tile start,
      List<Tile> zombieTiles,
      List<Tile> dogTiles,
      Tile exit,
      Optional<Tile> safe) {
    List<Position> zombieSpots = zombieTiles.stream().map(arena::centerOf).toList();
    int zombies = zombieSpots.size();
    List<EnemyPlacement> placements = new ArrayList<>();
    zombieSpots.forEach(spot -> placements.add(new EnemyPlacement(EnemyKind.ZOMBIE, spot)));
    dogTiles.forEach(
        tile -> placements.add(new EnemyPlacement(EnemyKind.DOG, arena.centerOf(tile))));
    SpawnPoint zombieSpawn =
        zombieSpots.isEmpty()
            ? new SpawnPoint.FixedSpot(arena.centerOf(exit))
            : new SpawnPoint.InSequence(zombieSpots);
    return new RoundRules(
        arena,
        arena.centerOf(start),
        zombieSpawn,
        ZombieKind.arcade().withRevival(ZombieRevival.inTheMaze()),
        DogKind.arcade(),
        SpawnSchedule.only(
            EnemyKind.ZOMBIE, Math.max(1, zombies), STORY_SPAWN_PAUSE, STORY_SPAWN_PAUSE),
        Optional.empty(),
        Optional.of(placements.size()),
        Optional.of(STORY_WALKING_PACE),
        Optional.of(exit),
        safe,
        placements);
  }

  public boolean allowsAnotherEnemyAfter(int enemiesSpawned) {
    return mostEnemiesInAll.filter(most -> enemiesSpawned >= most).isEmpty();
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
