package lurkingfear.game.infrastructure.audio;

import lurkingfear.game.domain.Sound;

final class SoundMix {

  private static final float FULL = 1;
  private static final float SHOT = 0.3f;
  private static final float SHOTGUN_SHOT = 0.3f;
  private static final float ZOMBIE_SHUFFLE = 3;
  private static final float BODY_IMPACT = 3;
  private static final float WALL_IMPACT = 3;
  private static final float ZOMBIE_LANDING = 3.5f;

  private SoundMix() {}

  static float volumeOf(Sound sound) {
    return switch (sound) {
      case PISTOL_SHOT, FAIRY_DUST_SMALL -> SHOT;
      case SHOTGUN_SHOT, FAIRY_DUST_BURST -> SHOTGUN_SHOT;
      case ZOMBIE_SHUFFLE_1, ZOMBIE_SHUFFLE_2, UNICORN_HOOVES_1, UNICORN_HOOVES_2 -> ZOMBIE_SHUFFLE;
      case BODY_IMPACT, SOFT_POP -> BODY_IMPACT;
      case WALL_IMPACT, BELL_PLING -> WALL_IMPACT;
      case ZOMBIE_SHOVE, ZOMBIE_FALL -> ZOMBIE_LANDING;
      default -> FULL;
    };
  }
}
