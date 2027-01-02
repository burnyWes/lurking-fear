package lurkingfear.game.domain;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Queue;
import java.util.Set;
import java.util.TreeMap;
import java.util.function.Consumer;
import java.util.stream.Stream;

public final class Arena {

  private static final double TO_TILE_CENTER = 0.5;
  private static final Distance EDGE_CLEARANCE = new Distance(TO_TILE_CENTER);
  private static final Distance WALKING_CLEARANCE = new Distance(0.1);
  private static final double SHOVING_CLEARANCE_METERS = 0.3;
  private static final double HUM_FULL_WITHIN_METERS = 0.1;
  private static final double HUM_SILENT_FROM_METERS = 1;
  private static final double MEASURING_TOLERANCE_METERS = 1e-9;
  private static final double JUST_BEFORE_THE_WINDOW_METERS = 0.001;
  private static final double INSPECTION_REACH_METERS = 0.5;
  private static final double INSPECTION_HALF_FAN_DEGREES = 30;
  private static final double INSPECTION_STEP_DEGREES = 5;
  private static final char DRAWN_FLOOR = '0';
  private static final char DRAWN_WALL = ' ';
  private static final List<String> STORY_LEVEL_ONE =
      List.of(
          "     s0Ps",
          "     s00s",
          "     m000",
          "     0000",
          "     ssm0",
          "        1",
          "        0",
          "        0",
          "E       0",
          "Z00000000");
  private static final List<Fixture> STORY_LEVEL_ONE_FIXTURES =
      List.of(
          Fixture.window(new Tile(6, 9), WallFace.Side.NORTH),
          Fixture.window(new Tile(8, 7), WallFace.Side.EAST),
          Fixture.window(new Tile(8, 2), WallFace.Side.EAST),
          Fixture.window(new Tile(2, 0), WallFace.Side.SOUTH),
          Fixture.window(new Tile(6, 0), WallFace.Side.SOUTH),
          Fixture.neonTube(new Tile(6, 8)),
          Fixture.neonTube(new Tile(7, 8)),
          Fixture.neonTube(new Tile(6, 6)),
          Fixture.neonTube(new Tile(7, 6)),
          Fixture.neonTube(new Tile(8, 1)),
          Fixture.neonTube(new Tile(4, 0)),
          Fixture.neonTube(new Tile(0, 0)),
          Fixture.drip(new Tile(8, 0)));
  private static final List<String> STORY_LEVEL_TWO =
      List.of(
          "   0000000",
          "   E  Z  0",
          "         0",
          "        000Z",
          "        0000",
          "        0000",
          "        0mm0",
          "        0mm0",
          " sZ000000000",
          "         0",
          " P       0",
          "000      0",
          "s000000000");
  private static final List<Fixture> STORY_LEVEL_TWO_FIXTURES =
      List.of(
          Fixture.window(new Tile(6, 12), WallFace.Side.NORTH),
          Fixture.window(new Tile(9, 12), WallFace.Side.EAST),
          Fixture.window(new Tile(11, 8), WallFace.Side.EAST),
          Fixture.window(new Tile(11, 4), WallFace.Side.EAST),
          Fixture.window(new Tile(9, 0), WallFace.Side.EAST),
          Fixture.window(new Tile(1, 0), WallFace.Side.SOUTH),
          Fixture.window(new Tile(5, 0), WallFace.Side.SOUTH),
          Fixture.neonTube(new Tile(7, 12)),
          Fixture.neonTube(new Tile(9, 11)),
          Fixture.neonTube(new Tile(9, 8)),
          Fixture.neonTube(new Tile(5, 4)),
          Fixture.neonTube(new Tile(8, 4)),
          Fixture.neonTube(new Tile(9, 2)),
          Fixture.neonTube(new Tile(3, 0)),
          Fixture.neonTube(new Tile(7, 0)),
          Fixture.drip(new Tile(11, 6)),
          Fixture.drip(new Tile(2, 4)),
          Fixture.drip(new Tile(2, 1)));
  private static final List<String> STORY_LEVEL_THREE =
      List.of(
          "        0Z0mmmm000000Z00000",
          "E       00002200000000Z0000",
          "00      000000Z000       00",
          "m0      00 0000 00       s0",
          "m0  sTm 0000000Z00  P    mZ",
          "m0  sZ0 0000000000  1    00",
          "00  00000Z00000000  0    0m",
          "Z0      3333333333  00   Z0",
          "m0  Z0  000Z000000   0   00",
          "00   0  00 000Z 00   0   0Z",
          "0000Z0mm0000000000   000000",
          "0sss000000000H0000   0000Z0");
  private static final List<Fixture> STORY_LEVEL_THREE_FIXTURES =
      List.of(
          Fixture.window(new Tile(9, 11), WallFace.Side.NORTH),
          Fixture.window(new Tile(10, 11), WallFace.Side.NORTH),
          Fixture.window(new Tile(12, 11), WallFace.Side.NORTH),
          Fixture.window(new Tile(13, 11), WallFace.Side.NORTH),
          Fixture.window(new Tile(15, 11), WallFace.Side.NORTH),
          Fixture.window(new Tile(16, 11), WallFace.Side.NORTH),
          Fixture.window(new Tile(19, 11), WallFace.Side.NORTH),
          Fixture.window(new Tile(22, 11), WallFace.Side.NORTH),
          Fixture.window(new Tile(25, 11), WallFace.Side.NORTH),
          Fixture.window(new Tile(1, 0), WallFace.Side.SOUTH),
          Fixture.window(new Tile(4, 0), WallFace.Side.SOUTH),
          Fixture.window(new Tile(7, 0), WallFace.Side.SOUTH),
          Fixture.window(new Tile(10, 0), WallFace.Side.SOUTH),
          Fixture.window(new Tile(12, 0), WallFace.Side.SOUTH),
          Fixture.window(new Tile(13, 0), WallFace.Side.SOUTH),
          Fixture.window(new Tile(15, 0), WallFace.Side.SOUTH),
          Fixture.window(new Tile(22, 0), WallFace.Side.SOUTH),
          Fixture.window(new Tile(25, 0), WallFace.Side.SOUTH),
          Fixture.window(new Tile(0, 1), WallFace.Side.WEST),
          Fixture.window(new Tile(0, 4), WallFace.Side.WEST),
          Fixture.window(new Tile(0, 7), WallFace.Side.WEST),
          Fixture.window(new Tile(26, 1), WallFace.Side.EAST),
          Fixture.window(new Tile(26, 4), WallFace.Side.EAST),
          Fixture.window(new Tile(26, 7), WallFace.Side.EAST),
          Fixture.window(new Tile(26, 10), WallFace.Side.EAST),
          Fixture.neonTube(new Tile(1, 2)),
          Fixture.neonTube(new Tile(1, 3)),
          Fixture.neonTube(new Tile(1, 5)),
          Fixture.neonTube(new Tile(1, 6)),
          Fixture.neonTube(new Tile(1, 8)),
          Fixture.neonTube(new Tile(1, 9)),
          Fixture.neonTube(new Tile(2, 1)),
          Fixture.neonTube(new Tile(3, 1)),
          Fixture.neonTube(new Tile(5, 0)),
          Fixture.neonTube(new Tile(5, 3)),
          Fixture.neonTube(new Tile(5, 6)),
          Fixture.neonTube(new Tile(7, 5)),
          Fixture.neonTube(new Tile(10, 5)),
          Fixture.neonTube(new Tile(11, 4)),
          Fixture.neonTube(new Tile(11, 6)),
          Fixture.neonTube(new Tile(12, 3)),
          Fixture.neonTube(new Tile(12, 7)),
          Fixture.neonTube(new Tile(12, 10)),
          Fixture.neonTube(new Tile(13, 3)),
          Fixture.neonTube(new Tile(13, 7)),
          Fixture.neonTube(new Tile(13, 10)),
          Fixture.neonTube(new Tile(14, 4)),
          Fixture.neonTube(new Tile(14, 6)),
          Fixture.neonTube(new Tile(15, 5)),
          Fixture.neonTube(new Tile(18, 10)),
          Fixture.neonTube(new Tile(20, 4)),
          Fixture.neonTube(new Tile(20, 10)),
          Fixture.neonTube(new Tile(21, 1)),
          Fixture.neonTube(new Tile(21, 10)),
          Fixture.neonTube(new Tile(23, 1)),
          Fixture.neonTube(new Tile(23, 10)),
          Fixture.neonTube(new Tile(24, 1)),
          Fixture.neonTube(new Tile(24, 10)),
          Fixture.neonTube(new Tile(25, 2)),
          Fixture.neonTube(new Tile(25, 3)),
          Fixture.neonTube(new Tile(25, 5)),
          Fixture.neonTube(new Tile(25, 6)),
          Fixture.neonTube(new Tile(25, 9)));
  private static final List<String> STORY_SAFE_TEST = List.of("T000E", "0   0", "P   0");
  private static final List<String> STORY_FIELD_TEST =
      List.of("E0033", "    0", "    0", "    0", "P1200");
  private static final List<String> STORY_OBSTACLE_TEST =
      List.of("E000000", "00Z0Z00", "00s0m00", "0000000", "000P000");
  private static final List<Fixture> STORY_OBSTACLE_TEST_FIXTURES =
      List.of(Fixture.window(new Tile(6, 0), WallFace.Side.EAST));
  private static final List<String> STORY_DOG_TEST =
      List.of("T0000", "0   0", "33333", "0   0", "P0H0E");
  private static final List<Fixture> STORY_DOG_TEST_FIXTURES =
      List.of(Fixture.window(new Tile(2, 0), WallFace.Side.SOUTH));

  private final Set<Tile> floor;
  private final Map<Tile, Barrier> obstacles;
  private final Map<TileMark, List<Tile>> marks;
  private final Map<FieldNumber, Set<Tile>> fields;
  private final int columns;
  private final int rows;
  private final List<WallFace> wallFaces;
  private final List<Fixture> fixtures;

  private Arena(
      Set<Tile> floor,
      Map<Tile, Barrier> obstacles,
      Map<TileMark, List<Tile>> marks,
      Map<FieldNumber, Set<Tile>> fields,
      List<Fixture> fixtures) {
    if (floor.isEmpty()) {
      throw new IllegalArgumentException("an arena needs at least one tile");
    }
    this.floor = Set.copyOf(floor);
    this.obstacles = Map.copyOf(obstacles);
    this.marks = new EnumMap<>(TileMark.class);
    marks.forEach((mark, tiles) -> this.marks.put(mark, List.copyOf(tiles)));
    this.fields = new TreeMap<>(Comparator.comparingInt(FieldNumber::value));
    fields.forEach((number, tiles) ->
        this.fields.put(number, Collections.unmodifiableSet(new LinkedHashSet<>(tiles))));
    this.columns = floorAndObstacles().mapToInt(Tile::column).max().orElseThrow() + 1;
    this.rows = floorAndObstacles().mapToInt(Tile::row).max().orElseThrow() + 1;
    this.wallFaces = collectWallFaces();
    fixtures.forEach(this::requireFitting);
    this.fixtures = List.copyOf(fixtures);
  }

  public static Arena rectangle(int columns, int rows) {
    if (columns < 1 || rows < 1) {
      throw new IllegalArgumentException("an arena needs at least one tile");
    }
    Set<Tile> floor = new HashSet<>();
    for (int column = 0; column < columns; column++) {
      for (int row = 0; row < rows; row++) {
        floor.add(new Tile(column, row));
      }
    }
    return new Arena(floor, Map.of(), Map.of(), Map.of(), List.of());
  }

  public static Arena drawn(List<String> rowsFromTop) {
    Set<Tile> floor = new HashSet<>();
    Map<Tile, Barrier> obstacles = new HashMap<>();
    Map<TileMark, List<Tile>> marks = new EnumMap<>(TileMark.class);
    Map<FieldNumber, Set<Tile>> fields = new HashMap<>();
    int rowCount = rowsFromTop.size();
    for (int line = 0; line < rowCount; line++) {
      String drawnRow = rowsFromTop.get(line);
      int row = rowCount - 1 - line;
      for (int column = 0; column < drawnRow.length(); column++) {
        char symbol = drawnRow.charAt(column);
        if (symbol == DRAWN_WALL) {
          continue;
        }
        Tile tile = new Tile(column, row);
        Optional<Barrier> obstacle = Barrier.drawnAs(symbol);
        if (obstacle.isPresent()) {
          obstacles.put(tile, obstacle.get());
          continue;
        }
        floor.add(tile);
        Optional<FieldNumber> field = FieldNumber.drawnAs(symbol);
        if (field.isPresent()) {
          fields.computeIfAbsent(field.get(), unused -> new LinkedHashSet<>()).add(tile);
        } else if (symbol != DRAWN_FLOOR) {
          TileMark mark =
              TileMark.drawnAs(symbol)
                  .orElseThrow(() -> new IllegalArgumentException("unknown tile " + symbol));
          List<Tile> marked = marks.computeIfAbsent(mark, unused -> new ArrayList<>());
          if (!marked.isEmpty() && !mark.allowsSeveral()) {
            throw new IllegalArgumentException("a mark may be drawn only once: " + symbol);
          }
          marked.add(tile);
        }
      }
    }
    return new Arena(floor, obstacles, marks, fields, List.of());
  }

  public static Arena withFloor(Set<Tile> floor) {
    return new Arena(floor, Map.of(), Map.of(), Map.of(), List.of());
  }

  public static Arena tutorial() {
    return rectangle(3, 20);
  }

  public static Arena arcade() {
    return rectangle(20, 20);
  }

  public static Arena storyLevelOne() {
    return drawn(STORY_LEVEL_ONE).withFixtures(STORY_LEVEL_ONE_FIXTURES);
  }

  public static Arena storyLevelTwo() {
    return drawn(STORY_LEVEL_TWO).withFixtures(STORY_LEVEL_TWO_FIXTURES);
  }

  public static Arena storyLevelThree() {
    return drawn(STORY_LEVEL_THREE).withFixtures(STORY_LEVEL_THREE_FIXTURES);
  }

  public static Arena storySafeTest() {
    return drawn(STORY_SAFE_TEST);
  }

  public static Arena storyFieldTest() {
    return drawn(STORY_FIELD_TEST);
  }

  public static Arena storyObstacleTest() {
    return drawn(STORY_OBSTACLE_TEST).withFixtures(STORY_OBSTACLE_TEST_FIXTURES);
  }

  public static Arena storyDogTest() {
    return drawn(STORY_DOG_TEST).withFixtures(STORY_DOG_TEST_FIXTURES);
  }

  public Arena withFixtures(List<Fixture> added) {
    return new Arena(floor, obstacles, marks, fields, added);
  }

  public Set<FieldNumber> drawnFields() {
    return Collections.unmodifiableSet(fields.keySet());
  }

  public Set<Tile> fieldTiles(FieldNumber number) {
    return fields.getOrDefault(number, Set.of());
  }

  public List<Fixture> fixtures() {
    return fixtures;
  }

  public Optional<Fixture> windowAt(Tile tile) {
    return Arrays.stream(WallFace.Side.values())
        .map(side -> Fixture.window(tile, side))
        .filter(fixtures::contains)
        .findFirst();
  }

  public boolean contains(Tile tile) {
    return floor.contains(tile);
  }

  public Set<Tile> floorTiles() {
    return floor;
  }

  public Map<Tile, Barrier> obstacles() {
    return obstacles;
  }

  public Optional<Barrier> barrierAt(Tile tile) {
    return barrierAt(tile.column(), tile.row());
  }

  int wallFaceCount() {
    return wallFaces.size();
  }

  public Map<Tile, Integer> walkingDistancesFrom(Tile start) {
    if (!contains(start)) {
      throw new IllegalArgumentException("the walk must start inside the arena");
    }
    Map<Tile, Integer> distances = new HashMap<>();
    Queue<Tile> frontier = new ArrayDeque<>();
    distances.put(start, 0);
    frontier.add(start);
    while (!frontier.isEmpty()) {
      Tile current = frontier.remove();
      int next = distances.get(current) + 1;
      for (Tile neighbor : floorNeighborsOf(current)) {
        if (!distances.containsKey(neighbor)) {
          distances.put(neighbor, next);
          frontier.add(neighbor);
        }
      }
    }
    return Map.copyOf(distances);
  }

  public Tile tileMarked(TileMark mark) {
    if (mark.allowsSeveral()) {
      throw new IllegalArgumentException("a mark drawn several times has no single tile: " + mark);
    }
    return tilesMarked(mark).stream()
        .findFirst()
        .orElseThrow(() -> new IllegalArgumentException("the arena has no tile marked " + mark));
  }

  public List<Tile> tilesMarked(TileMark mark) {
    return marks.getOrDefault(mark, List.of());
  }

  public Tile bottomMiddle() {
    return new Tile(columns / 2, 0);
  }

  public Tile topMiddle() {
    return new Tile(columns / 2, rows - 1);
  }

  public Position middle() {
    return new Position(columns / 2.0, rows / 2.0);
  }

  public Position centerOf(Tile tile) {
    if (!contains(tile)) {
      throw new IllegalArgumentException("tile lies outside the arena");
    }
    return new Position(tile.column() + TO_TILE_CENTER, tile.row() + TO_TILE_CENTER);
  }

  public Position centerOf(Collection<Tile> tiles) {
    if (tiles.isEmpty()) {
      throw new IllegalArgumentException("the center needs at least one tile");
    }
    Position center =
        new Position(
            tiles.stream()
                .mapToDouble(tile -> centerOf(tile).rightMeters())
                .average()
                .orElseThrow(),
            tiles.stream()
                .mapToDouble(tile -> centerOf(tile).aheadMeters())
                .average()
                .orElseThrow());
    if (!isFloorAt(center)) {
      throw new IllegalArgumentException("the center of the tiles lies inside a wall");
    }
    return center;
  }

  public Position edgeSpotFacing(Position from, Angle direction) {
    Position walkingHit = traceRay(from, direction, Ray.WALKING, Arena::ignoreTile).hit();
    return walkingHit.towards(from, EDGE_CLEARANCE);
  }

  public Position wallHitFrom(Position origin, Angle aim) {
    return traceRay(origin, aim, Ray.SIGHT, Arena::ignoreTile).hit();
  }

  public Obstruction obstructionFrom(Position origin, Angle direction) {
    RayEnd end = traceRay(origin, direction, Ray.WALKING, Arena::ignoreTile);
    return new Obstruction(end.barrier(), origin.distanceTo(end.hit()));
  }

  public Optional<Inspected> inspectableAhead(Position from, Angle facing) {
    Optional<Inspected> nearestToTheFacing = Optional.empty();
    double smallestOffset = Double.POSITIVE_INFINITY;
    for (double offset = -INSPECTION_HALF_FAN_DEGREES;
        offset <= INSPECTION_HALF_FAN_DEGREES;
        offset += INSPECTION_STEP_DEGREES) {
      Optional<Inspected> struck = inspectedAlong(from, facing.plus(new Angle(offset)));
      if (struck.isPresent() && Math.abs(offset) < smallestOffset) {
        nearestToTheFacing = struck;
        smallestOffset = Math.abs(offset);
      }
    }
    return nearestToTheFacing;
  }

  private Optional<Inspected> inspectedAlong(Position from, Angle direction) {
    RayEnd end = traceRay(from, direction, Ray.WALKING, Arena::ignoreTile);
    if (from.distanceTo(end.hit()).meters()
        > INSPECTION_REACH_METERS + MEASURING_TOLERANCE_METERS) {
      return Optional.empty();
    }
    if (end.barrier() != Barrier.WALL) {
      return Optional.of(new Inspected.Obstacle(new Tile(end.column(), end.row()), end.barrier()));
    }
    return fixtures.stream()
        .filter(fixture -> fixture.kind() == FixtureKind.WINDOW)
        .filter(window -> liesOnTheWindow(end.hit(), window))
        .<Inspected>map(Inspected.Window::new)
        .findFirst();
  }

  private static boolean liesOnTheWindow(Position hit, Fixture window) {
    List<Position> edges = window.windowEdges();
    return hit.distanceToSegment(edges.getFirst(), edges.getLast()).meters()
        < MEASURING_TOLERANCE_METERS;
  }

  public List<Tile> tilesCrossed(Position origin, Angle aim) {
    List<Tile> crossed = new ArrayList<>();
    crossed.add(tileUnder(origin));
    traceRay(origin, aim, Ray.WALKING, crossed::add);
    return List.copyOf(crossed);
  }

  public Set<Tile> roomTiles() {
    Set<Tile> roomTiles = new HashSet<>();
    for (Tile corner : floorAndObstacles().toList()) {
      if (isRoomArea(corner.column() + 1, corner.row())
          && isRoomArea(corner.column(), corner.row() + 1)
          && isRoomArea(corner.column() + 1, corner.row() + 1)) {
        roomTiles.add(corner);
        roomTiles.add(new Tile(corner.column() + 1, corner.row()));
        roomTiles.add(new Tile(corner.column(), corner.row() + 1));
        roomTiles.add(new Tile(corner.column() + 1, corner.row() + 1));
      }
    }
    return Set.copyOf(roomTiles);
  }

  public Optional<Set<Tile>> roomAround(Tile tile) {
    Set<Tile> roomTiles = roomTiles();
    if (!roomTiles.contains(tile)) {
      return Optional.empty();
    }
    Set<Tile> room = new HashSet<>();
    Queue<Tile> frontier = new ArrayDeque<>();
    room.add(tile);
    frontier.add(tile);
    while (!frontier.isEmpty()) {
      for (Tile neighbor : neighborsOf(frontier.remove(), this::isRoomArea)) {
        if (roomTiles.contains(neighbor) && room.add(neighbor)) {
          frontier.add(neighbor);
        }
      }
    }
    return Optional.of(Set.copyOf(room));
  }

  private static void ignoreTile(Tile crossed) {}

  private RayEnd traceRay(Position origin, Angle aim, Ray ray, Consumer<Tile> crossed) {
    int column = lineOf(origin.rightMeters());
    int row = lineOf(origin.aheadMeters());
    if (!isFloor(column, row)) {
      throw new IllegalArgumentException("a shot must start inside the arena");
    }
    double rightward = Math.sin(aim.radians());
    double ahead = Math.cos(aim.radians());
    int columnStep = rightward > 0 ? 1 : -1;
    int rowStep = ahead > 0 ? 1 : -1;
    double toNextColumn = rayLengthToNextLine(origin.rightMeters(), column, rightward);
    double toNextRow = rayLengthToNextLine(origin.aheadMeters(), row, ahead);
    double perColumn = rightward == 0 ? Double.POSITIVE_INFINITY : 1 / Math.abs(rightward);
    double perRow = ahead == 0 ? Double.POSITIVE_INFINITY : 1 / Math.abs(ahead);
    while (true) {
      double travelled;
      if (toNextColumn <= toNextRow) {
        travelled = toNextColumn;
        column += columnStep;
        toNextColumn += perColumn;
      } else {
        travelled = toNextRow;
        row += rowStep;
        toNextRow += perRow;
      }
      Optional<Barrier> barrier = barrierAt(column, row);
      if (barrier.filter(ray::stopsAt).isPresent()) {
        Position hit =
            new Position(
                origin.rightMeters() + travelled * rightward,
                origin.aheadMeters() + travelled * ahead);
        return new RayEnd(hit, barrier.get(), column, row);
      }
      crossed.accept(new Tile(column, row));
    }
  }

  public boolean canSee(Position from, Position to) {
    if (!isFloorAt(from)) {
      return false;
    }
    double apart = from.distanceTo(to).meters();
    if (apart == 0) {
      return true;
    }
    RayEnd end = traceRay(from, from.bearingTo(to), Ray.SIGHT, Arena::ignoreTile);
    return from.distanceTo(end.hit()).meters() >= apart - MEASURING_TOLERANCE_METERS
        || endsInsideObstacleAt(end, to);
  }

  private boolean endsInsideObstacleAt(RayEnd end, Position spot) {
    return end.barrier() != Barrier.WALL
        && end.column() == lineOf(spot.rightMeters())
        && end.row() == lineOf(spot.aheadMeters());
  }

  public boolean canWalkStraight(Position from, Position to) {
    if (!isFloorAt(from)) {
      return false;
    }
    double apart = from.distanceTo(to).meters();
    if (apart == 0) {
      return true;
    }
    Position walkingHit = traceRay(from, from.bearingTo(to), Ray.WALKING, Arena::ignoreTile).hit();
    return from.distanceTo(walkingHit).meters() >= apart - MEASURING_TOLERANCE_METERS;
  }

  public Position nextWaypoint(Position from, Position to) {
    if (canWalkStraight(from, to) || !isFloorAt(from) || !isFloorAt(to)) {
      return to;
    }
    List<Tile> path = shortestPath(tileUnder(from), tileUnder(to));
    if (path.size() < 2) {
      return to;
    }
    List<Position> waypoints = new ArrayList<>();
    for (int index = 1; index < path.size() - 1; index++) {
      waypoints.add(centerOf(path.get(index)));
    }
    waypoints.add(to);
    for (int index = waypoints.size() - 1; index >= 0; index--) {
      if (canWalkStraight(from, waypoints.get(index))) {
        return waypoints.get(index);
      }
    }
    return waypoints.getFirst();
  }

  public Stride walk(Position from, Angle direction, Distance distance) {
    return move(from, direction, distance, WALKING_CLEARANCE);
  }

  public Stride move(Position from, Angle direction, Distance distance, Distance clearance) {
    return moveKeepingClear(
        from,
        Math.sin(direction.radians()) * distance.meters(),
        Math.cos(direction.radians()) * distance.meters(),
        clearance.meters());
  }

  public Stride shoved(Position from, Position target, Distance push) {
    Angle away = from.bearingTo(target);
    return moveKeepingClear(
        target,
        Math.sin(away.radians()) * push.meters(),
        Math.cos(away.radians()) * push.meters(),
        SHOVING_CLEARANCE_METERS);
  }

  public List<WallHum> wallHumsAround(Position listener) {
    List<WallHum> hums = new ArrayList<>();
    for (WallFace face : wallFaces) {
      Position nearest = face.nearestPointTo(listener);
      Loudness loudness = humLoudnessAt(listener.distanceTo(nearest));
      if (!loudness.isSilent() && canSee(listener, face.justBefore(nearest))) {
        hums.add(new WallHum(nearest, loudness, face.barrier()));
      }
    }
    return hums;
  }

  public List<AmbientSound> ambienceAround(Position listener) {
    return ambienceAround(listener, Set.of());
  }

  public List<AmbientSound> ambienceAround(Position listener, Set<Fixture> broken) {
    List<AmbientSound> ambience = new ArrayList<>();
    for (Fixture fixture : fixtures) {
      boolean isBroken = broken.contains(fixture);
      Optional<Sound> loop = isBroken ? Optional.of(Sound.RAIN_OPEN) : fixture.kind().loop();
      Distance heardUpTo = isBroken ? Fixture.BROKEN_WINDOW_HEARD_UP_TO : Fixture.HEARD_UP_TO;
      Loudness loudness = fixture.loudnessFor(listener, heardUpTo);
      if (loop.isPresent() && !loudness.isSilent()) {
        ambience.add(
            new AmbientSound(fixture, loop.get(), loudness, !canSee(listener, fixture.spot())));
      }
    }
    return ambience;
  }

  public List<Fixture> windowsInSightOf(Position listener) {
    return fixtures.stream()
        .filter(fixture -> fixture.kind() == FixtureKind.WINDOW)
        .filter(window -> isInSight(listener, justBeforeTheWindow(window.spot())))
        .toList();
  }

  private boolean isInSight(Position listener, Position beforeTheWindow) {
    boolean hiddenBehindAnObstacle =
        barrierAt(tileUnder(beforeTheWindow)).filter(Barrier::blocksSight).isPresent();
    return !hiddenBehindAnObstacle && canSee(listener, beforeTheWindow);
  }

  private Position justBeforeTheWindow(Position onWallEdge) {
    if (isWhole(onWallEdge.rightMeters())) {
      int eastColumn = (int) Math.rint(onWallEdge.rightMeters());
      double towardsTheRoom =
          isRoomArea(eastColumn, lineOf(onWallEdge.aheadMeters()))
              ? JUST_BEFORE_THE_WINDOW_METERS
              : -JUST_BEFORE_THE_WINDOW_METERS;
      return new Position(eastColumn + towardsTheRoom, onWallEdge.aheadMeters());
    }
    int northRow = (int) Math.rint(onWallEdge.aheadMeters());
    double towardsTheRoom =
        isRoomArea(lineOf(onWallEdge.rightMeters()), northRow)
            ? JUST_BEFORE_THE_WINDOW_METERS
            : -JUST_BEFORE_THE_WINDOW_METERS;
    return new Position(onWallEdge.rightMeters(), northRow + towardsTheRoom);
  }

  private void requireFitting(Fixture fixture) {
    Position spot = fixture.spot();
    boolean fits;
    if (fixture.kind() == FixtureKind.WINDOW) {
      fits = liesOnWallEdge(spot);
    } else if (fixture.kind().hangsFromCeiling()) {
      fits = isRoomArea(lineOf(spot.rightMeters()), lineOf(spot.aheadMeters()));
    } else {
      fits = isFloorAt(spot);
    }
    if (!fits) {
      throw new IllegalArgumentException("the fixture does not fit the arena: " + fixture);
    }
  }

  private boolean liesOnWallEdge(Position spot) {
    boolean onColumnLine = isWhole(spot.rightMeters());
    boolean onRowLine = isWhole(spot.aheadMeters());
    if (onColumnLine == onRowLine) {
      return false;
    }
    int column = onColumnLine ? (int) Math.rint(spot.rightMeters()) : lineOf(spot.rightMeters());
    int row = onRowLine ? (int) Math.rint(spot.aheadMeters()) : lineOf(spot.aheadMeters());
    int beforeColumn = onColumnLine ? column - 1 : column;
    int beforeRow = onColumnLine ? row : row - 1;
    boolean roomBefore = isRoomArea(beforeColumn, beforeRow);
    boolean roomBehind = isRoomArea(column, row);
    Optional<Barrier> beyondTheRoom =
        roomBefore ? barrierAt(column, row) : barrierAt(beforeColumn, beforeRow);
    return roomBefore != roomBehind && beyondTheRoom.equals(Optional.of(Barrier.WALL));
  }

  private static boolean isWhole(double meters) {
    return Math.abs(meters - Math.rint(meters)) < MEASURING_TOLERANCE_METERS;
  }

  private static Loudness humLoudnessAt(Distance apart) {
    double closeness =
        Math.max(
            0,
            Math.min(
                1,
                (HUM_SILENT_FROM_METERS - apart.meters())
                    / (HUM_SILENT_FROM_METERS - HUM_FULL_WITHIN_METERS)));
    return new Loudness(closeness * closeness);
  }

  private Stride moveKeepingClear(
      Position start, double rightward, double ahead, double clearance) {
    double reachedRight =
        reachable(Axis.EAST_WEST, start.rightMeters(), start.aheadMeters(), rightward, clearance);
    double reachedAhead =
        reachable(Axis.NORTH_SOUTH, start.aheadMeters(), reachedRight, ahead, clearance);
    boolean rightCapped =
        Math.abs(start.rightMeters() + rightward - reachedRight) > MEASURING_TOLERANCE_METERS;
    boolean aheadCapped =
        Math.abs(start.aheadMeters() + ahead - reachedAhead) > MEASURING_TOLERANCE_METERS;
    boolean headOn =
        (rightCapped && atLeastAsLarge(rightward, ahead))
            || (aheadCapped && atLeastAsLarge(ahead, rightward));
    return new Stride(new Position(reachedRight, reachedAhead), rightCapped || aheadCapped, headOn);
  }

  private static boolean atLeastAsLarge(double meters, double otherMeters) {
    return Math.abs(meters) >= Math.abs(otherMeters) - MEASURING_TOLERANCE_METERS;
  }

  private double reachable(Axis axis, double along, double across, double move, double clearance) {
    if (move == 0) {
      return along;
    }
    int currentLine = lineOf(along);
    List<Integer> crossLines = crossLinesCovered(axis, currentLine, across, clearance);
    if (move > 0) {
      int farthestLine = (int) Math.ceil(along + move + clearance) - 1;
      for (int line = currentLine + 1; line <= farthestLine; line++) {
        if (isWallAcross(axis, line, crossLines)) {
          return Math.max(along, line - clearance);
        }
      }
      return along + move;
    }
    int farthestLine = lineOf(along + move - clearance);
    for (int line = currentLine - 1; line >= farthestLine; line--) {
      if (isWallAcross(axis, line, crossLines)) {
        return Math.min(along, line + 1 + clearance);
      }
    }
    return along + move;
  }

  private List<Integer> crossLinesCovered(
      Axis axis, int currentLine, double across, double clearance) {
    int ownLine = lineOf(across);
    int lowest = lineOf(across - clearance);
    int highest = (int) Math.ceil(across + clearance) - 1;
    List<Integer> covered = new ArrayList<>();
    for (int line = lowest; line <= highest; line++) {
      if (line == ownLine || isFloor(axis, currentLine, line)) {
        covered.add(line);
      }
    }
    return covered;
  }

  private boolean isWallAcross(Axis axis, int line, List<Integer> crossLines) {
    return crossLines.stream().anyMatch(across -> !isFloor(axis, line, across));
  }

  private boolean isFloor(Axis axis, int along, int across) {
    return axis == Axis.EAST_WEST ? isFloor(along, across) : isFloor(across, along);
  }

  private List<Tile> shortestPath(Tile start, Tile goal) {
    Map<Tile, Tile> cameFrom = new HashMap<>();
    Queue<Tile> frontier = new ArrayDeque<>();
    cameFrom.put(start, start);
    frontier.add(start);
    while (!frontier.isEmpty()) {
      Tile current = frontier.remove();
      if (current.equals(goal)) {
        return pathTo(goal, cameFrom);
      }
      for (Tile neighbor : floorNeighborsOf(current)) {
        if (!cameFrom.containsKey(neighbor)) {
          cameFrom.put(neighbor, current);
          frontier.add(neighbor);
        }
      }
    }
    return List.of();
  }

  private static List<Tile> pathTo(Tile goal, Map<Tile, Tile> cameFrom) {
    List<Tile> path = new ArrayList<>();
    Tile step = goal;
    path.add(step);
    while (!cameFrom.get(step).equals(step)) {
      step = cameFrom.get(step);
      path.add(step);
    }
    Collections.reverse(path);
    return path;
  }

  private List<Tile> floorNeighborsOf(Tile tile) {
    return neighborsOf(tile, this::isFloor);
  }

  private List<Tile> neighborsOf(Tile tile, TileTest belongs) {
    List<Tile> neighbors = new ArrayList<>();
    for (WallFace.Side side : WallFace.Side.values()) {
      int column = tile.column() + side.rightward();
      int row = tile.row() + side.ahead();
      if (belongs.holdsAt(column, row)) {
        neighbors.add(new Tile(column, row));
      }
    }
    return neighbors;
  }

  private List<WallFace> collectWallFaces() {
    Map<FaceLine, List<Integer>> edgesByLine = new LinkedHashMap<>();
    floor.stream()
        .sorted(Comparator.comparingInt(Tile::row).thenComparingInt(Tile::column))
        .forEach(tile -> {
          for (WallFace.Side towardsWall : WallFace.Side.values()) {
            Optional<Barrier> barrier =
                barrierAt(
                    tile.column() + towardsWall.rightward(), tile.row() + towardsWall.ahead());
            if (barrier.isPresent()) {
              FaceLine line = FaceLine.of(tile, towardsWall, barrier.get());
              edgesByLine
                  .computeIfAbsent(line, unused -> new ArrayList<>())
                  .add(line.startOf(tile));
            }
          }
        });
    List<WallFace> faces = new ArrayList<>();
    edgesByLine.forEach((line, starts) -> faces.addAll(line.facesFrom(starts)));
    return List.copyOf(faces);
  }

  private boolean isFloorAt(Position position) {
    return isFloor(lineOf(position.rightMeters()), lineOf(position.aheadMeters()));
  }

  private boolean isFloor(int column, int row) {
    return column >= 0 && row >= 0 && floor.contains(new Tile(column, row));
  }

  private boolean isRoomArea(int column, int row) {
    return column >= 0
        && row >= 0
        && (floor.contains(new Tile(column, row)) || obstacles.containsKey(new Tile(column, row)));
  }

  private Optional<Barrier> barrierAt(int column, int row) {
    if (isFloor(column, row)) {
      return Optional.empty();
    }
    if (column < 0 || row < 0) {
      return Optional.of(Barrier.WALL);
    }
    return Optional.of(obstacles.getOrDefault(new Tile(column, row), Barrier.WALL));
  }

  private Stream<Tile> floorAndObstacles() {
    return Stream.concat(floor.stream(), obstacles.keySet().stream());
  }

  private static Tile tileUnder(Position position) {
    return new Tile(lineOf(position.rightMeters()), lineOf(position.aheadMeters()));
  }

  private static int lineOf(double meters) {
    return (int) Math.floor(meters);
  }

  private static double rayLengthToNextLine(double start, int line, double step) {
    if (step > 0) {
      return (line + 1 - start) / step;
    }
    if (step < 0) {
      return (line - start) / step;
    }
    return Double.POSITIVE_INFINITY;
  }

  @Override
  public boolean equals(Object other) {
    return other instanceof Arena arena
        && floor.equals(arena.floor)
        && obstacles.equals(arena.obstacles)
        && marks.equals(arena.marks)
        && fields.equals(arena.fields)
        && fixtures.equals(arena.fixtures);
  }

  @Override
  public int hashCode() {
    return Objects.hash(floor, obstacles, marks, fields, fixtures);
  }

  @Override
  public String toString() {
    return "Arena[" + columns + "x" + rows + ", " + floor.size() + " tiles]";
  }

  private enum Axis {
    EAST_WEST,
    NORTH_SOUTH
  }

  private enum Ray {
    SIGHT,
    WALKING;

    boolean stopsAt(Barrier barrier) {
      return this == WALKING || barrier.blocksSight();
    }
  }

  @FunctionalInterface
  private interface TileTest {
    boolean holdsAt(int column, int row);
  }

  private record RayEnd(Position hit, Barrier barrier, int column, int row) {}

  private record FaceLine(
      WallFace.Side floorSide, boolean runsEastWest, int offset, Barrier barrier) {

    static FaceLine of(Tile tile, WallFace.Side towardsWall, Barrier barrier) {
      return switch (towardsWall) {
        case NORTH -> new FaceLine(WallFace.Side.SOUTH, true, tile.row() + 1, barrier);
        case SOUTH -> new FaceLine(WallFace.Side.NORTH, true, tile.row(), barrier);
        case EAST -> new FaceLine(WallFace.Side.WEST, false, tile.column() + 1, barrier);
        case WEST -> new FaceLine(WallFace.Side.EAST, false, tile.column(), barrier);
      };
    }

    int startOf(Tile tile) {
      return runsEastWest ? tile.column() : tile.row();
    }

    List<WallFace> facesFrom(List<Integer> edgeStarts) {
      List<Integer> sorted = edgeStarts.stream().sorted().toList();
      List<WallFace> faces = new ArrayList<>();
      int faceStart = sorted.getFirst();
      int faceEnd = faceStart + 1;
      for (int start : sorted.subList(1, sorted.size())) {
        if (start != faceEnd) {
          faces.add(faceBetween(faceStart, faceEnd));
          faceStart = start;
        }
        faceEnd = start + 1;
      }
      faces.add(faceBetween(faceStart, faceEnd));
      return faces;
    }

    private WallFace faceBetween(int start, int end) {
      return runsEastWest
          ? new WallFace(new Position(start, offset), new Position(end, offset), floorSide, barrier)
          : new WallFace(
              new Position(offset, start), new Position(offset, end), floorSide, barrier);
    }
  }
}
