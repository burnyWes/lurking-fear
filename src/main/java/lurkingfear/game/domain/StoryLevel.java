package lurkingfear.game.domain;

import java.util.Arrays;
import java.util.Optional;

public enum StoryLevel {
  ONE(1),
  TWO(2);

  private final int number;

  StoryLevel(int number) {
    this.number = number;
  }

  public int number() {
    return number;
  }

  public Arena arena() {
    return switch (this) {
      case ONE -> Arena.storyLevelOne();
      case TWO -> Arena.storyLevelTwo();
    };
  }

  public Optional<StoryLevel> next() {
    return switch (this) {
      case ONE -> Optional.of(TWO);
      case TWO -> Optional.empty();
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
    };
  }

  public static Optional<StoryLevel> unlockedBy(StoryPassword password) {
    return Arrays.stream(values())
        .filter(level -> level.password().equals(Optional.of(password)))
        .findFirst();
  }
}
