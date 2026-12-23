package lurkingfear.game.infrastructure.audio;

import lurkingfear.game.domain.Sound;

final class SoundMix {

  private static final float FULL = 1;
  private static final float SHOT = 0.4f;
  private static final float SHOTGUN_SHOT = 0.4f;
  private static final float BODY_IMPACT = 2;
  private static final float WALL_IMPACT = 2;

  private SoundMix() {}

  static float volumeOf(Sound sound) {
    return switch (sound) {
      case PISTOL_SHOT -> SHOT;
      case SHOTGUN_SHOT -> SHOTGUN_SHOT;
      case BODY_IMPACT -> BODY_IMPACT;
      case WALL_IMPACT -> WALL_IMPACT;
      default -> FULL;
    };
  }
}
