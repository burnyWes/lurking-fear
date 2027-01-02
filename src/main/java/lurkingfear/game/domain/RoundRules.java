package lurkingfear.game.domain;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Stream;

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
    List<EnemyPlacement> placements,
    List<Goal> goals,
    List<HintField> hints,
    Optional<TriggerField> trigger,
    DogKind boss,
    FindSpots finds,
    boolean invulnerable) {

  private static final int TUTORIAL_MOST_ZOMBIES = 1;
  private static final Milliseconds TUTORIAL_SPAWN_PAUSE = new Milliseconds(5000);
  private static final int TUTORIAL_KILLS_TO_CLEAR = 5;
  private static final List<Integer> TUTORIAL_SPAWN_ROWS = List.of(2, 5, 10, 15, 19);
  private static final Milliseconds STORY_SPAWN_PAUSE = new Milliseconds(0);
  private static final Speed STORY_WALKING_PACE = new Speed(1);

  public RoundRules {
    placements = List.copyOf(placements);
    goals = List.copyOf(goals);
    hints = List.copyOf(hints);
    Objects.requireNonNull(trigger);
    Objects.requireNonNull(boss);
    Objects.requireNonNull(finds);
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
      Optional<Tile> safe,
      List<EnemyPlacement> placements,
      List<Goal> goals,
      List<HintField> hints,
      Optional<TriggerField> trigger,
      DogKind boss,
      FindSpots finds) {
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
        safe,
        placements,
        goals,
        hints,
        trigger,
        boss,
        finds,
        false);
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
      Optional<Tile> safe,
      List<EnemyPlacement> placements,
      List<Goal> goals,
      List<HintField> hints,
      Optional<TriggerField> trigger,
      DogKind boss) {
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
        safe,
        placements,
        goals,
        hints,
        trigger,
        boss,
        FindSpots.none());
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
      Optional<Tile> safe,
      List<EnemyPlacement> placements,
      List<Goal> goals,
      List<HintField> hints) {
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
        safe,
        placements,
        goals,
        hints,
        Optional.empty(),
        DogKind.boss());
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
      Optional<Tile> safe,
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
        safe,
        placements,
        Stream.concat(safe.<Goal>map(Goal.Safe::new).stream(), exit.map(Goal.Exit::new).stream())
            .toList(),
        List.of());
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
    RoundRules rules =
        story(arena, level.fields(), level.goalChain())
            .withFinds(FindSpots.drawn(level.findDrawing(), arena, level.findSpots()));
    return level.isTest() ? rules.withInvulnerability() : rules;
  }

  public RoundRules withFinds(FindSpots placed) {
    return new RoundRules(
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
        safe,
        placements,
        goals,
        hints,
        trigger,
        boss,
        placed,
        invulnerable);
  }

  public RoundRules withInvulnerability() {
    return new RoundRules(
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
        safe,
        placements,
        goals,
        hints,
        trigger,
        boss,
        finds,
        true);
  }

  static RoundRules story(Arena arena, List<EventField> fields, List<ChainLink> chain) {
    Tile exit = arena.tileMarked(TileMark.EXIT);
    Optional<Tile> safe = arena.tilesMarked(TileMark.SAFE).stream().findFirst();
    Map<FieldNumber, FieldKind> kinds = kindsOf(fields, arena);
    requireKindsFittingTheChain(kinds, chain);
    if (safe.isPresent() != chain.contains(ChainLink.SAFE)) {
      throw new IllegalArgumentException("a drawn safe and a safe in the chain go together");
    }
    List<Goal> goals = chain.stream().map(link -> goalOf(link, kinds, arena, exit, safe)).toList();
    List<HintField> hints =
        fields.stream()
            .filter(field -> field.kind() == FieldKind.HINT)
            .map(field -> new HintField(field.number(), arena.fieldTiles(field.number())))
            .toList();
    return walkingToTheExit(
        arena,
        arena.tileMarked(TileMark.PLAYER),
        arena.tilesMarked(TileMark.ZOMBIE),
        List.of(),
        exit,
        safe,
        goals,
        hints,
        triggerOf(fields, chain, arena));
  }

  public static RoundRules random(GeneratedLevel level) {
    return walkingToTheExit(
        level.arena(),
        level.start(),
        level.zombies(),
        level.dogs(),
        level.exit(),
        Optional.empty(),
        List.of(new Goal.Exit(level.exit())),
        List.of(),
        Optional.empty());
  }

  private static Optional<TriggerField> triggerOf(
      List<EventField> fields, List<ChainLink> chain, Arena arena) {
    List<EventField> triggers =
        fields.stream().filter(field -> field.kind() == FieldKind.TRIGGER).toList();
    if (triggers.size() > 1) {
      throw new IllegalArgumentException("a level holds at most one trigger field");
    }
    Optional<Tile> entrance = arena.tilesMarked(TileMark.DOG_ENTRANCE).stream().findFirst();
    if (entrance.isPresent() == triggers.isEmpty()) {
      throw new IllegalArgumentException("a dog entrance and a trigger field go together");
    }
    if (triggers.isEmpty()) {
      return Optional.empty();
    }
    EventField field = triggers.getFirst();
    field
        .armedAfter()
        .filter(link -> !chain.contains(link))
        .ifPresent(link -> {
          throw new IllegalArgumentException("the trigger waits for a link outside the chain");
        });
    Tile entranceTile = entrance.get();
    Fixture window =
        arena
            .windowAt(entranceTile)
            .orElseThrow(
                () -> new IllegalArgumentException("the dog entrance needs a window to break in"));
    return Optional.of(
        new TriggerField(
            field.number(),
            arena.fieldTiles(field.number()),
            field.armedAfter(),
            arena.centerOf(entranceTile),
            window));
  }

  private static Map<FieldNumber, FieldKind> kindsOf(List<EventField> fields, Arena arena) {
    Map<FieldNumber, FieldKind> kinds = new HashMap<>();
    for (EventField field : fields) {
      if (kinds.put(field.number(), field.kind()) != null) {
        throw new IllegalArgumentException("a field may be declared only once: " + field);
      }
    }
    if (!kinds.keySet().equals(arena.drawnFields())) {
      throw new IllegalArgumentException(
          "the drawn fields "
              + arena.drawnFields()
              + " differ from the declared fields "
              + kinds.keySet());
    }
    return kinds;
  }

  private static void requireKindsFittingTheChain(
      Map<FieldNumber, FieldKind> kinds, List<ChainLink> chain) {
    kinds.forEach((number, kind) -> {
      boolean inTheChain = chain.contains(new ChainLink.Field(number));
      if (inTheChain != kind.belongsToTheChain()) {
        throw new IllegalArgumentException(
            "field " + number.value() + " of kind " + kind + " does not fit the chain");
      }
    });
  }

  private static Goal goalOf(
      ChainLink link,
      Map<FieldNumber, FieldKind> kinds,
      Arena arena,
      Tile exit,
      Optional<Tile> safe) {
    return switch (link) {
      case ChainLink.Exit unused -> new Goal.Exit(exit);
      case ChainLink.Safe unused -> new Goal.Safe(safe.orElseThrow());
      case ChainLink.Field field -> {
        FieldKind kind = kinds.get(field.number());
        if (kind == null) {
          throw new IllegalArgumentException(
              "the chain names an undeclared field: " + field.number().value());
        }
        Goal.Field goal =
            new Goal.Field(
                field.number(), arena.fieldTiles(field.number()), kind == FieldKind.PINGING);
        if (goal.pings()) {
          requirePingSpotOnTheFloor(goal, arena);
        }
        yield goal;
      }
    };
  }

  private static void requirePingSpotOnTheFloor(Goal goal, Arena arena) {
    goal.pingSpotIn(arena);
  }

  private static RoundRules walkingToTheExit(
      Arena arena,
      Tile start,
      List<Tile> zombieTiles,
      List<Tile> dogTiles,
      Tile exit,
      Optional<Tile> safe,
      List<Goal> goals,
      List<HintField> hints,
      Optional<TriggerField> trigger) {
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
        placements,
        goals,
        hints,
        trigger,
        DogKind.boss());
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
