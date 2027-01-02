package lurkingfear.game.domain;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

public enum StoryLevel {
  ONE("Level 1"),
  TWO("Level 2"),
  THREE("Level 3"),
  SAFE_TEST("Testlevel"),
  FIELD_TEST("Testlevel"),
  OBSTACLE_TEST("Testlevel"),
  DOG_TEST("Testlevel");

  private static final int PASSWORD_START_PISTOL_ROUNDS = 30;
  private static final List<String> LEVEL_ONE_FIND_SPOTS =
      List.of(
          "     a00b",
          "     a00b",
          "     c000",
          "     0000",
          "     dde0",
          "        0",
          "        0",
          "        0",
          "0       0",
          "000000000");
  private static final List<String> LEVEL_TWO_FIND_SPOTS =
      List.of(
          "   0000000",
          "   0  0  0",
          "         0",
          "        0000",
          "        0000",
          "        0000",
          "        0db0",
          "        0dd0",
          " c0000000000",
          "         0",
          " 0       0",
          "000      0",
          "a000000000");
  private static final List<String> LEVEL_THREE_FIND_SPOTS =
      List.of(
          "        000cccc000000000000",
          "0       0000000000000000000",
          "00      0000000000       00",
          "e0      00 0000 00       b0",
          "m0  a0d 0000000000  0    m0",
          "m0  a00 0000000000  0    00",
          "00  00000000000000  0    0m",
          "00      0000000000  00   00",
          "m0  00  0000000000   0   00",
          "00   0  00 0000 00   0   00",
          "000000mm0000000000   000000",
          "0sss00000000000000   000000");

  private final String title;

  StoryLevel(String title) {
    this.title = title;
  }

  public String title() {
    return title;
  }

  public boolean isTest() {
    return switch (this) {
      case ONE, TWO, THREE -> false;
      case SAFE_TEST, FIELD_TEST, OBSTACLE_TEST, DOG_TEST -> true;
    };
  }

  public Arena arena() {
    return switch (this) {
      case ONE -> Arena.storyLevelOne();
      case TWO -> Arena.storyLevelTwo();
      case THREE -> Arena.storyLevelThree();
      case SAFE_TEST -> Arena.storySafeTest();
      case FIELD_TEST -> Arena.storyFieldTest();
      case OBSTACLE_TEST -> Arena.storyObstacleTest();
      case DOG_TEST -> Arena.storyDogTest();
    };
  }

  public CompassDirection startFacing() {
    return switch (this) {
      case ONE, TWO, THREE -> CompassDirection.SOUTH;
      case SAFE_TEST, OBSTACLE_TEST, DOG_TEST -> CompassDirection.NORTH;
      case FIELD_TEST -> CompassDirection.EAST;
    };
  }

  public Optional<StoryLevel> next() {
    return switch (this) {
      case ONE -> Optional.of(TWO);
      case TWO -> Optional.of(THREE);
      case THREE, SAFE_TEST, FIELD_TEST, OBSTACLE_TEST, DOG_TEST -> Optional.empty();
    };
  }

  public Optional<StoryPassword> password() {
    return switch (this) {
      case ONE -> Optional.empty();
      case TWO ->
          Optional.of(
              StoryPassword.of(
                  PasswordStroke.LEFT,
                  PasswordStroke.UP,
                  PasswordStroke.RIGHT,
                  PasswordStroke.RIGHT));
      case THREE ->
          Optional.of(
              StoryPassword.of(
                  PasswordStroke.UP,
                  PasswordStroke.RIGHT,
                  PasswordStroke.DOWN,
                  PasswordStroke.LEFT));
      case SAFE_TEST ->
          Optional.of(
              StoryPassword.of(
                  PasswordStroke.DOWN, PasswordStroke.DOWN, PasswordStroke.UP, PasswordStroke.UP));
      case FIELD_TEST ->
          Optional.of(
              StoryPassword.of(
                  PasswordStroke.LEFT,
                  PasswordStroke.LEFT,
                  PasswordStroke.RIGHT,
                  PasswordStroke.RIGHT));
      case OBSTACLE_TEST ->
          Optional.of(
              StoryPassword.of(
                  PasswordStroke.UP, PasswordStroke.UP, PasswordStroke.DOWN, PasswordStroke.DOWN));
      case DOG_TEST ->
          Optional.of(
              StoryPassword.of(
                  PasswordStroke.RIGHT,
                  PasswordStroke.RIGHT,
                  PasswordStroke.LEFT,
                  PasswordStroke.LEFT));
    };
  }

  public List<EventField> fields() {
    return switch (this) {
      case ONE -> List.of(EventField.of(1, FieldKind.HINT));
      case TWO, SAFE_TEST, OBSTACLE_TEST -> List.of();
      case FIELD_TEST ->
          List.of(
              EventField.of(1, FieldKind.SILENT),
              EventField.of(2, FieldKind.HINT),
              EventField.of(3, FieldKind.PINGING));
      case THREE ->
          List.of(
              EventField.of(1, FieldKind.SILENT),
              EventField.of(2, FieldKind.PINGING),
              EventField.trigger(3, ChainLink.SAFE));
      case DOG_TEST -> List.of(EventField.trigger(3, ChainLink.SAFE));
    };
  }

  public List<ChainLink> goalChain() {
    return switch (this) {
      case ONE, TWO, OBSTACLE_TEST -> List.of(ChainLink.EXIT);
      case SAFE_TEST, DOG_TEST -> List.of(ChainLink.SAFE, ChainLink.EXIT);
      case THREE -> List.of(ChainLink.field(1), ChainLink.field(2), ChainLink.SAFE, ChainLink.EXIT);
      case FIELD_TEST -> List.of(ChainLink.field(1), ChainLink.field(3), ChainLink.EXIT);
    };
  }

  public List<String> findDrawing() {
    return switch (this) {
      case ONE -> LEVEL_ONE_FIND_SPOTS;
      case TWO -> LEVEL_TWO_FIND_SPOTS;
      case THREE -> LEVEL_THREE_FIND_SPOTS;
      case SAFE_TEST, FIELD_TEST, OBSTACLE_TEST, DOG_TEST -> List.of();
    };
  }

  public List<FindSpot> findSpots() {
    return switch (this) {
      case ONE ->
          List.of(
              FindSpot.empty('a'),
              FindSpot.empty('b'),
              FindSpot.holding('c', new Find(FindKind.PISTOL_ROUNDS, 30)),
              FindSpot.empty('d'),
              FindSpot.holding('e', new Find(FindKind.MEDIKIT, 1)));
      case TWO ->
          List.of(
              FindSpot.holding('a', new Find(FindKind.PISTOL_ROUNDS, 30)),
              FindSpot.holding('b', new Find(FindKind.PISTOL_ROUNDS, 30)),
              FindSpot.holding('c', new Find(FindKind.MEDIKIT, 1)),
              FindSpot.empty('d'));
      case THREE ->
          List.of(
              FindSpot.holding('a', new Find(FindKind.SHOTGUN, 1)),
              FindSpot.holding('b', new Find(FindKind.SHOTGUN_SHELLS, 6)),
              FindSpot.empty('c'),
              FindSpot.holding('d', new Find(FindKind.MEDIKIT, 1)),
              FindSpot.holding('e', new Find(FindKind.PISTOL_ROUNDS, 30)));
      case SAFE_TEST, FIELD_TEST, OBSTACLE_TEST, DOG_TEST -> List.of();
    };
  }

  public Loadout startLoadout() {
    return switch (this) {
      case ONE -> Loadout.storyStart();
      case TWO, THREE ->
          Loadout.withAPistolOnly(Reserve.limited(PASSWORD_START_PISTOL_ROUNDS, 0), 1);
      case SAFE_TEST, FIELD_TEST, OBSTACLE_TEST, DOG_TEST -> Loadout.fresh();
    };
  }

  public static Optional<StoryLevel> unlockedBy(StoryPassword password) {
    return Arrays.stream(values())
        .filter(level -> level.password().equals(Optional.of(password)))
        .findFirst();
  }
}
