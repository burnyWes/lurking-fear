package lurkingfear.game.domain;

import java.util.List;

public enum PauseMenuItem {
  CONTINUE,
  MAIN_MENU;

  public static List<PauseMenuItem> fromLeftToRight() {
    return List.of(values());
  }
}
