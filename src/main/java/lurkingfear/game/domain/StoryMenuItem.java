package lurkingfear.game.domain;

import java.util.List;

public enum StoryMenuItem {
  BACK,
  LOAD,
  NEW_GAME;

  public static List<StoryMenuItem> fromLeftToRight() {
    return List.of(values());
  }

  public static StoryMenuItem front() {
    return NEW_GAME;
  }
}
