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

  private final String title;

  StoryLevel(String title) {
    this.title = title;
  }

  public String title() {
    return title;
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

  public static Optional<StoryLevel> unlockedBy(StoryPassword password) {
    return Arrays.stream(values())
        .filter(level -> level.password().equals(Optional.of(password)))
        .findFirst();
  }
}
