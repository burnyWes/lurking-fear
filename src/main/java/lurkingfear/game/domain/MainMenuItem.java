package lurkingfear.game.domain;

import java.util.List;

public enum MainMenuItem {
  TUTORIAL,
  ARCADE,
  HIGHSCORE,
  OPTIONS;

  public static List<MainMenuItem> fromLeftToRight() {
    return List.of(values());
  }
}
