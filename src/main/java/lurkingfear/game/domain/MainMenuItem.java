package lurkingfear.game.domain;

import java.util.List;

public enum MainMenuItem {
  TUTORIAL,
  STORY,
  RANDOM,
  ARCADE,
  HIGHSCORE,
  OPTIONS;

  public static List<MainMenuItem> fromLeftToRight() {
    return List.of(values());
  }

  public static MainMenuItem front() {
    return STORY;
  }
}
