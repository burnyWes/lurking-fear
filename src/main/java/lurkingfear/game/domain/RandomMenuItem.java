package lurkingfear.game.domain;

import java.util.List;

public enum RandomMenuItem {
  BACK,
  SIZE,
  ZOMBIES,
  DOGS,
  START;

  public static List<RandomMenuItem> fromLeftToRight() {
    return List.of(values());
  }

  public static RandomMenuItem front() {
    return START;
  }
}
