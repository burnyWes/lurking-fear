package lurkingfear.game.domain;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

public enum Vibration {
  MENU_UNSELECT(8),
  MENU_SELECT(15),
  WALL_BUMP(30),
  SAFE_CLUNK(30),
  MENU_TRANSITION(30),
  HIT(40),
  HEADSHOT(40, 60, 40),
  BITE(200),
  DEATH(300, 100, 300);

  private final List<Milliseconds> pattern;

  Vibration(long... alternatingBuzzAndPause) {
    this.pattern = Arrays.stream(alternatingBuzzAndPause).mapToObj(Milliseconds::new).toList();
  }

  public static Optional<Vibration> accompanying(Sound sound) {
    return switch (sound) {
      case BODY_IMPACT -> Optional.of(HIT);
      case HEADSHOT -> Optional.of(HEADSHOT);
      case PLAYER_HURT -> Optional.of(BITE);
      case PLAYER_DEATH -> Optional.of(DEATH);
      case MENU_SELECT -> Optional.of(MENU_SELECT);
      case MENU_UNSELECT -> Optional.of(MENU_UNSELECT);
      case MENU_OPEN, MENU_CLOSE -> Optional.of(MENU_TRANSITION);
      case WALL_BUMP -> Optional.of(WALL_BUMP);
      case SAFE_CLUNK -> Optional.of(SAFE_CLUNK);
      default -> Optional.empty();
    };
  }

  public List<Milliseconds> pattern() {
    return pattern;
  }

  public Milliseconds duration() {
    return pattern.stream().reduce(new Milliseconds(0), Milliseconds::plus);
  }

  public boolean isAtLeastAsStrongAs(Vibration other) {
    return compareTo(other) >= 0;
  }
}
