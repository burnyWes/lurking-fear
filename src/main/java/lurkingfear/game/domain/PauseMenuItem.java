package lurkingfear.game.domain;

import java.util.List;

public enum PauseMenuItem {
  CONTINUE,
  OPTIONS,
  MAIN_MENU;

  public static List<PauseMenuItem> fromLeftToRight() {
    return List.of(values());
  }
}
