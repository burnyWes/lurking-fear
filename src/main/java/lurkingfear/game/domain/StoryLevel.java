package lurkingfear.game.domain;

import java.util.Arrays;
import java.util.Optional;

public enum StoryLevel {
  ONE("Level 1"),
  TWO("Level 2"),
  SAFE_TEST("Testlevel");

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
      case SAFE_TEST -> Arena.storySafeTest();
    };
  }

  public CompassDirection startFacing() {
    return switch (this) {
      case ONE -> CompassDirection.SOUTH;
      case TWO, SAFE_TEST -> CompassDirection.NORTH;
    };
  }

  public Optional<StoryLevel> next() {
    return switch (this) {
      case ONE -> Optional.of(TWO);
      case TWO, SAFE_TEST -> Optional.empty();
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
      case SAFE_TEST ->
          Optional.of(
              StoryPassword.of(
                  PasswordStroke.DOWN, PasswordStroke.DOWN, PasswordStroke.UP, PasswordStroke.UP));
    };
  }

  public static Optional<StoryLevel> unlockedBy(StoryPassword password) {
    return Arrays.stream(values())
        .filter(level -> level.password().equals(Optional.of(password)))
        .findFirst();
  }
}
