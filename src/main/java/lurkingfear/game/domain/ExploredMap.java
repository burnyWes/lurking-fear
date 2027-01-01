package lurkingfear.game.domain;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

public final class ExploredMap {

  private static final int[][] STRAIGHT_STEPS = {{0, 1}, {1, 0}, {0, -1}, {-1, 0}};
  private static final int[][] DIAGONAL_STEPS = {{1, 1}, {1, -1}, {-1, -1}, {-1, 1}};
  private static final List<Angle> MAIN_DIRECTIONS =
      List.of(new Angle(0), new Angle(90), new Angle(180), new Angle(-90));
  private static final double HALF_METERS_PER_METER = 2;
  private static final double CLOSEST_WALL_METERS = 0.5;
  private static final double CLOSEST_TARGET_METERS = 1;

  private final Arena arena;
  private final Optional<Tile> exit;
  private final Set<Tile> revealed = new HashSet<>();
  private final Set<Tile> revealedObstacles = new HashSet<>();

  public ExploredMap(Arena arena, Optional<Tile> exit) {
    this.arena = arena;
    this.exit = exit;
  }

  public void reveal(Tile standingOn) {
    revealIfFloorOrObstacle(standingOn.column(), standingOn.row());
    for (int[] step : STRAIGHT_STEPS) {
      revealIfFloorOrObstacle(standingOn.column() + step[0], standingOn.row() + step[1]);
    }
    for (int[] step : DIAGONAL_STEPS) {
      boolean seenPastACorner =
          isFloor(standingOn.column() + step[0], standingOn.row())
              || isFloor(standingOn.column(), standingOn.row() + step[1]);
      if (seenPastACorner) {
        revealIfFloorOrObstacle(standingOn.column() + step[0], standingOn.row() + step[1]);
      }
    }
  }

  public Set<Tile> revealedFloor() {
    return Set.copyOf(revealed);
  }

  public Set<Tile> obstacles() {
    return Set.copyOf(revealedObstacles);
  }

  public Share exploration() {
    return Share.of(revealed.size(), arena.floorTiles().size());
  }

  public List<WallLine> wallLines() {
    List<WallLine> lines = new ArrayList<>();
    revealedFloorAndObstacles().stream()
        .sorted(Comparator.comparingInt(Tile::row).thenComparingInt(Tile::column))
        .forEach(tile -> {
          int left = tile.column();
          int bottom = tile.row();
          if (isWall(left, bottom + 1)) {
            lines.add(line(left, bottom + 1, left + 1, bottom + 1));
          }
          if (isWall(left + 1, bottom)) {
            lines.add(line(left + 1, bottom, left + 1, bottom + 1));
          }
          if (isWall(left, bottom - 1)) {
            lines.add(line(left, bottom, left + 1, bottom));
          }
          if (isWall(left - 1, bottom)) {
            lines.add(line(left, bottom, left, bottom + 1));
          }
        });
    return List.copyOf(lines);
  }

  public Optional<Tile> revealedExit() {
    return exit.filter(revealed::contains);
  }

  public TileBounds bounds() {
    return TileBounds.around(revealedFloorAndObstacles());
  }

  public MapPicture picture(Position player, Angle facing, MapView view) {
    return picture(player, facing, view, Set.of());
  }

  public MapPicture picture(Position player, Angle facing, MapView view, Set<Tile> goal) {
    return picture(player, facing, view, goal, List.of());
  }

  public MapPicture picture(
      Position player, Angle facing, MapView view, Set<Tile> goal, List<Set<Tile>> findAreas) {
    Set<Tile> shownFindAreas = new HashSet<>();
    revealedOf(findAreas).forEach(shownFindAreas::addAll);
    return new MapPicture(
        revealedFloor(),
        obstacles(),
        wallLines(),
        revealedExit(),
        revealedOf(goal),
        shownFindAreas,
        player,
        facing,
        view);
  }

  public List<Set<Tile>> revealedOf(List<Set<Tile>> areas) {
    Set<Tile> known = revealedFloorAndObstacles();
    return areas.stream()
        .map(area -> {
          Set<Tile> seen = new HashSet<>(area);
          seen.retainAll(known);
          return Set.copyOf(seen);
        })
        .filter(seen -> !seen.isEmpty())
        .toList();
  }

  public Surroundings surroundingsOf(Position player, Angle facing, DirectionStyle style) {
    return surroundingsOf(player, facing, style, Set.of());
  }

  public Surroundings surroundingsOf(
      Position player, Angle facing, DirectionStyle style, Set<Tile> goal) {
    return surroundingsOf(player, facing, style, goal, List.of());
  }

  public Surroundings surroundingsOf(
      Position player,
      Angle facing,
      DirectionStyle style,
      Set<Tile> goal,
      List<Set<Tile>> findAreas) {
    Tile standingOn = tileUnder(player);
    List<Set<Tile>> revealedFindAreas = revealedOf(findAreas);
    return new Surroundings(
        CompassDirection.of(facing),
        wallDirectionsFor(facing, style).stream()
            .map(direction -> wallReadingTowards(player, direction))
            .toList(),
        placeAround(standingOn),
        revealedExit().map(exit -> readingFrom(player, exit)),
        nearestReadingOf(player, revealedOf(goal)),
        revealedFindAreas.stream().anyMatch(area -> area.contains(standingOn)),
        revealedFindAreas.stream()
            .filter(area -> !area.contains(standingOn))
            .map(area -> nearestTileOf(player, revealedOf(area)))
            .flatMap(Optional::stream)
            .sorted(Comparator.comparingDouble(tile -> metersTo(player, tile)))
            .map(nearest -> readingFrom(player, nearest))
            .toList());
  }

  private Optional<TargetReading> nearestReadingOf(Position player, Set<Tile> tiles) {
    return nearestTileOf(player, tiles).map(nearest -> readingFrom(player, nearest));
  }

  private Optional<Tile> nearestTileOf(Position player, Set<Tile> tiles) {
    return tiles.stream().min(Comparator.comparingDouble(tile -> metersTo(player, tile)));
  }

  private double metersTo(Position player, Tile tile) {
    return player.distanceTo(arena.centerOf(tile)).meters();
  }

  private Set<Tile> revealedOf(Set<Tile> tiles) {
    Set<Tile> seen = new HashSet<>(tiles);
    seen.retainAll(revealed);
    return Set.copyOf(seen);
  }

  private static List<Angle> wallDirectionsFor(Angle facing, DirectionStyle style) {
    return switch (style) {
      case COMPASS -> MAIN_DIRECTIONS;
      case RELATIVE ->
          MAIN_DIRECTIONS.stream()
              .map(turn -> new Angle(facing.degrees() + turn.degrees()))
              .toList();
    };
  }

  private WallReading wallReadingTowards(Position player, Angle direction) {
    boolean allRevealed =
        arena.tilesCrossed(player, direction).stream().allMatch(revealed::contains);
    if (!allRevealed) {
      return new WallReading(direction, Optional.empty());
    }
    Obstruction obstruction = arena.obstructionFrom(player, direction);
    double meters = obstruction.distance().meters();
    double halfMeters = Math.round(meters * HALF_METERS_PER_METER) / HALF_METERS_PER_METER;
    Distance spoken = new Distance(Math.max(CLOSEST_WALL_METERS, halfMeters));
    return new WallReading(direction, Optional.of(new Obstruction(obstruction.barrier(), spoken)));
  }

  private Place placeAround(Tile standingOn) {
    return arena
        .roomAround(standingOn)
        .<Place>map(room -> new Place.Room(sizeOfRevealed(room), passagesOutOf(room)))
        .orElseGet(() -> new Place.Passage(revealedFloorDirectionsAround(standingOn)));
  }

  private Optional<RoomSize> sizeOfRevealed(Set<Tile> room) {
    if (!revealedFloorAndObstacles().containsAll(room)) {
      return Optional.empty();
    }
    TileBounds bounds = TileBounds.around(room);
    return Optional.of(
        new RoomSize(
            bounds.rightColumn() - bounds.leftColumn() + 1,
            bounds.topRow() - bounds.bottomRow() + 1));
  }

  private List<Angle> passagesOutOf(Set<Tile> room) {
    List<Angle> passages = new ArrayList<>();
    Set<Tile> known = revealedFloorAndObstacles();
    for (int side = 0; side < STRAIGHT_STEPS.length; side++) {
      int[] step = STRAIGHT_STEPS[side];
      boolean leadsOut =
          room.stream()
              .map(tile -> neighborOf(tile, step))
              .flatMap(Optional::stream)
              .anyMatch(next -> known.contains(next) && !room.contains(next));
      if (leadsOut) {
        passages.add(MAIN_DIRECTIONS.get(side));
      }
    }
    return passages;
  }

  private List<Angle> revealedFloorDirectionsAround(Tile standingOn) {
    List<Angle> continuations = new ArrayList<>();
    for (int side = 0; side < STRAIGHT_STEPS.length; side++) {
      if (neighborOf(standingOn, STRAIGHT_STEPS[side]).filter(revealed::contains).isPresent()) {
        continuations.add(MAIN_DIRECTIONS.get(side));
      }
    }
    return continuations;
  }

  private TargetReading readingFrom(Position player, Tile target) {
    Position targetCenter = arena.centerOf(target);
    double meters =
        Math.max(CLOSEST_TARGET_METERS, Math.round(player.distanceTo(targetCenter).meters()));
    return new TargetReading(player.bearingTo(targetCenter), new Distance(meters));
  }

  private static Optional<Tile> neighborOf(Tile tile, int[] step) {
    int column = tile.column() + step[0];
    int row = tile.row() + step[1];
    return column >= 0 && row >= 0 ? Optional.of(new Tile(column, row)) : Optional.empty();
  }

  private static Tile tileUnder(Position position) {
    return new Tile(
        (int) Math.floor(position.rightMeters()), (int) Math.floor(position.aheadMeters()));
  }

  private void revealIfFloorOrObstacle(int column, int row) {
    if (column < 0 || row < 0) {
      return;
    }
    Tile tile = new Tile(column, row);
    Optional<Barrier> barrier = arena.barrierAt(tile);
    if (barrier.isEmpty()) {
      revealed.add(tile);
    } else if (barrier.get() != Barrier.WALL) {
      revealedObstacles.add(tile);
    }
  }

  private Set<Tile> revealedFloorAndObstacles() {
    Set<Tile> tiles = new HashSet<>(revealed);
    tiles.addAll(revealedObstacles);
    return tiles;
  }

  private boolean isFloor(int column, int row) {
    return column >= 0 && row >= 0 && arena.contains(new Tile(column, row));
  }

  private boolean isWall(int column, int row) {
    return column < 0
        || row < 0
        || arena.barrierAt(new Tile(column, row)).equals(Optional.of(Barrier.WALL));
  }

  private static WallLine line(int fromColumn, int fromRow, int toColumn, int toRow) {
    return new WallLine(new Position(fromColumn, fromRow), new Position(toColumn, toRow));
  }
}
