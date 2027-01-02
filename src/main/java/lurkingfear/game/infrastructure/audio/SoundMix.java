package lurkingfear.game.infrastructure.audio;

import lurkingfear.game.domain.Sound;

final class SoundMix {

  private static final float FULL = 1;
  private static final float SHOT = 0.3f;
  private static final float SHOTGUN_SHOT = 0.3f;
  private static final float FAIRY_DUST = 0.21f;
  private static final float SOFT_POP = 4.8f;
  private static final float KISS = 2;
  private static final float ZOMBIE_SHUFFLE = 3;
  private static final float BODY_IMPACT = 3;
  private static final float WALL_IMPACT = 3;
  private static final float ZOMBIE_LANDING = 3.5f;
  private static final float DOG_BARK = 3;
  private static final float WALL_HUM = 0.035f;
  private static final float RAIN_ON_WINDOW = 0.45f;
  private static final float RAIN_OPEN = 0.9f;
  private static final float WINDOW_SHATTER = 3;
  private static final float WIND_CHIME = 1.5f;
  private static final float NEON_HUM = 0.0075f;
  private static final float NEON_FLICKER = 0.25f;
  private static final float DRIP = 0.4f;
  private static final float MENU_EDGE = 0.35f;
  private static final float SAME_AS_ENEMIES = 1;
  private static final float HALF_AS_STEEP_AS_ENEMIES = 0.5f;
  private static final float UNLIMITED_METERS = Float.POSITIVE_INFINITY;
  private static final float EXIT_PING_FARTHEST_METERS = 4;

  private SoundMix() {}

  static float volumeOf(Sound sound) {
    return switch (sound) {
      case PISTOL_SHOT -> SHOT;
      case SHOTGUN_SHOT -> SHOTGUN_SHOT;
      case FAIRY_DUST_SMALL, FAIRY_DUST_BURST -> FAIRY_DUST;
      case ZOMBIE_SHUFFLE_1,
          ZOMBIE_SHUFFLE_2,
          UNICORN_HOOVES_1,
          UNICORN_HOOVES_2,
          DOG_PAWS_1,
          DOG_PAWS_2,
          PUPPY_PAWS_1,
          PUPPY_PAWS_2 ->
          ZOMBIE_SHUFFLE;
      case BODY_IMPACT -> BODY_IMPACT;
      case SOFT_POP -> SOFT_POP;
      case UNICORN_KISS -> KISS;
      case DOG_BARK -> DOG_BARK;
      case WALL_IMPACT, BELL_PLING -> WALL_IMPACT;
      case ZOMBIE_SHOVE, ZOMBIE_FALL, ZOMBIE_RISE, DOG_FALL, PLUSH_THUMP -> ZOMBIE_LANDING;
      case RAIN_ON_WINDOW -> RAIN_ON_WINDOW;
      case RAIN_OPEN -> RAIN_OPEN;
      case WINDOW_SHATTER -> WINDOW_SHATTER;
      case WIND_CHIME -> WIND_CHIME;
      case NEON_HUM -> NEON_HUM;
      case NEON_FLICKER_1, NEON_FLICKER_2 -> NEON_FLICKER;
      case DRIP_1, DRIP_2, DRIP_3, DRIP_4 -> DRIP;
      case MENU_EDGE_LEFT, MENU_EDGE_RIGHT, MENU_EDGE_GLASS_LEFT, MENU_EDGE_GLASS_RIGHT ->
          MENU_EDGE;
      default -> FULL;
    };
  }

  static float rolloffOf(Sound sound) {
    return sound == Sound.EXIT_PING ? HALF_AS_STEEP_AS_ENEMIES : SAME_AS_ENEMIES;
  }

  static float farthestHeardOf(Sound sound) {
    return sound == Sound.EXIT_PING ? EXIT_PING_FARTHEST_METERS : UNLIMITED_METERS;
  }

  static float wallHum() {
    return WALL_HUM;
  }
}
