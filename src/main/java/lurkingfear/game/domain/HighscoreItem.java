package lurkingfear.game.domain;

import java.util.List;

public enum HighscoreItem {
  BACK,
  RECORD;

  public static List<HighscoreItem> fromLeftToRight() {
    return List.of(values());
  }
}
