package lurkingfear.game.domain;

import java.util.List;

public enum ResultMenuItem {
  RETRY,
  RANDOM_MENU,
  MAIN_MENU;

  public static List<ResultMenuItem> fromLeftToRight(boolean withRandomMenu) {
    return withRandomMenu ? List.of(RETRY, RANDOM_MENU, MAIN_MENU) : List.of(RETRY, MAIN_MENU);
  }
}
