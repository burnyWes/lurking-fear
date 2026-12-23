package lurkingfear.game.infrastructure.audio;

import lurkingfear.game.domain.Sound;

final class SoundMix {

  private static final float FULL = 1;
  private static final float SHOT = 0.4f;
  private static final float SHOTGUN_SHOT = 0.4f;
  private static final float ZOMBIE_SHUFFLE = 1.5f;
  private static final float BODY_IMPACT = 3;
  private static final float WALL_IMPACT = 3;
  private static final float ZOMBIE_LANDING = 3.5f;

  private SoundMix() {}

  static float volumeOf(Sound sound) {
    return switch (sound) {
      case PISTOL_SHOT -> SHOT;
      case SHOTGUN_SHOT -> SHOTGUN_SHOT;
      case ZOMBIE_SHUFFLE_1, ZOMBIE_SHUFFLE_2 -> ZOMBIE_SHUFFLE;
      case BODY_IMPACT -> BODY_IMPACT;
      case WALL_IMPACT -> WALL_IMPACT;
      case ZOMBIE_SHOVE, ZOMBIE_FALL -> ZOMBIE_LANDING;
      default -> FULL;
    };
  }
}
