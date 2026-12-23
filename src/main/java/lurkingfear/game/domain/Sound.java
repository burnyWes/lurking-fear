package lurkingfear.game.domain;

import java.util.List;

public enum Sound {
  ZOMBIE_SHUFFLE_1,
  ZOMBIE_SHUFFLE_2,
  ZOMBIE_MOAN_1,
  ZOMBIE_MOAN_2,
  ZOMBIE_MOAN_3,
  ZOMBIE_MOAN_4,
  BODY_IMPACT,
  HEADSHOT,
  ZOMBIE_DEATH,
  WALL_IMPACT,
  PISTOL_SHOT,
  PISTOL_EMPTY,
  PISTOL_RELOAD;

  public static final List<Sound> ZOMBIE_MOANS =
      List.of(ZOMBIE_MOAN_1, ZOMBIE_MOAN_2, ZOMBIE_MOAN_3, ZOMBIE_MOAN_4);
}
