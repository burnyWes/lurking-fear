package lurkingfear.game.infrastructure.audio;

import lurkingfear.game.domain.Sound;

final class SoundFiles {

  private static final String FOLDER = "sounds/";

  private SoundFiles() {}

  static String fileOf(Sound sound) {
    return switch (sound) {
      case ZOMBIE_SHUFFLE_1 -> "enemies/zombie/shuffle-01.wav";
      case ZOMBIE_SHUFFLE_2 -> "enemies/zombie/shuffle-02.wav";
      case ZOMBIE_MOAN_1 -> "enemies/zombie/moan-01.wav";
      case ZOMBIE_MOAN_2 -> "enemies/zombie/moan-02.wav";
      case ZOMBIE_MOAN_3 -> "enemies/zombie/moan-03.wav";
      case ZOMBIE_MOAN_4 -> "enemies/zombie/moan-04.wav";
      case BODY_IMPACT -> "impacts/body.wav";
      case HEADSHOT -> "enemies/zombie/headshot.wav";
      case ZOMBIE_DEATH -> "enemies/zombie/death.wav";
      case ZOMBIE_FALL -> "enemies/zombie/fall.wav";
      case ZOMBIE_RISE -> "enemies/zombie/rise.wav";
      case ZOMBIE_BITE -> "enemies/zombie/bite.wav";
      case ZOMBIE_SHOVE -> "enemies/zombie/shove.wav";
      case DOG_PAWS_1 -> "enemies/dog/paws-01.wav";
      case DOG_PAWS_2 -> "enemies/dog/paws-02.wav";
      case DOG_GROWL_1 -> "enemies/dog/growl-01.wav";
      case DOG_GROWL_2 -> "enemies/dog/growl-02.wav";
      case DOG_GROWL_3 -> "enemies/dog/growl-03.wav";
      case DOG_BARK -> "enemies/dog/bark.wav";
      case DOG_YELP -> "enemies/dog/yelp.wav";
      case DOG_DEATH -> "enemies/dog/death.wav";
      case DOG_FALL -> "enemies/dog/fall.wav";
      case PLAYER_HURT -> "player/hurt.wav";
      case PLAYER_HEALED -> "items/medikit.wav";
      case PLAYER_DEATH -> "player/death.wav";
      case HEARTBEAT -> "player/heartbeat.wav";
      case PLAYER_STEP_1 -> "player/step-01.wav";
      case PLAYER_STEP_2 -> "player/step-02.wav";
      case PLAYER_STEP_3 -> "player/step-03.wav";
      case WALL_BUMP -> "player/wall-bump.wav";
      case SAFE_TICK -> "safe/tick.wav";
      case SAFE_CLUNK -> "safe/clunk.wav";
      case SAFE_LOCK -> "safe/lock.wav";
      case SAFE_RATTLE -> "safe/rattle.wav";
      case SAFE_OPEN -> "safe/open.wav";
      case EXIT_PING,
          MENU_EDGE_LEFT,
          MENU_EDGE_RIGHT,
          MENU_EDGE_GLASS_LEFT,
          MENU_EDGE_GLASS_RIGHT ->
          throw new IllegalArgumentException("a synthesized sound has no file");
      case AIM_CRITICAL_ON -> "player/aim-critical-on.wav";
      case AIM_CRITICAL_OFF -> "player/aim-critical-off.wav";
      case AIM_HIT_ON -> "player/aim-hit-on.wav";
      case AIM_HIT_OFF -> "player/aim-hit-off.wav";
      case WALL_IMPACT -> "impacts/concrete.wav";
      case PISTOL_SHOT -> "weapons/pistol/shot.wav";
      case PISTOL_EMPTY -> "weapons/pistol/empty.wav";
      case PISTOL_MAGAZINE_OUT -> "weapons/pistol/reload-01.wav";
      case PISTOL_MAGAZINE_IN -> "weapons/pistol/reload-02.wav";
      case PISTOL_SWITCH -> "weapons/pistol/switch.wav";
      case SHOTGUN_SHOT -> "weapons/shotgun/shot.wav";
      case SHOTGUN_EMPTY -> "weapons/shotgun/empty.wav";
      case SHOTGUN_MAGAZINE_OUT -> "weapons/shotgun/reload-01.wav";
      case SHOTGUN_MAGAZINE_IN -> "weapons/shotgun/reload-02.wav";
      case SHOTGUN_SWITCH -> "weapons/shotgun/switch.wav";
      case MENU_SELECT -> "menu/select.wav";
      case MENU_UNSELECT -> "menu/unselect.wav";
      case MENU_OPEN -> "menu/open.wav";
      case MENU_CLOSE -> "menu/close.wav";
      case MAP_ZOOM_IN -> "menu/zoom-in.wav";
      case MAP_ZOOM_OUT -> "menu/zoom-out.wav";
      case UNICORN_HOOVES_1 -> "cute/unicorn/hooves-01.wav";
      case UNICORN_HOOVES_2 -> "cute/unicorn/hooves-02.wav";
      case UNICORN_NEIGH_1 -> "cute/unicorn/neigh-01.wav";
      case UNICORN_NEIGH_2 -> "cute/unicorn/neigh-02.wav";
      case UNICORN_NEIGH_3 -> "cute/unicorn/neigh-03.wav";
      case UNICORN_NEIGH_4 -> "cute/unicorn/neigh-04.wav";
      case UNICORN_SNORT -> "cute/unicorn/snort.wav";
      case UNICORN_KISS -> "cute/unicorn/kiss.wav";
      case PUPPY_PAWS_1 -> "cute/puppy/paws-01.wav";
      case PUPPY_PAWS_2 -> "cute/puppy/paws-02.wav";
      case PUPPY_GRUMBLE_1 -> "cute/puppy/grumble-01.wav";
      case PUPPY_GRUMBLE_2 -> "cute/puppy/grumble-02.wav";
      case PUPPY_GRUMBLE_3 -> "cute/puppy/grumble-03.wav";
      case PUPPY_YAP -> "cute/puppy/yap.wav";
      case PUPPY_SQUEAL -> "cute/puppy/squeal.wav";
      case PUPPY_SIGH -> "cute/puppy/sigh.wav";
      case PLUSH_THUMP -> "cute/puppy/plush-thump.wav";
      case SOFT_POP -> "cute/impacts/pop.wav";
      case BELL_PLING -> "cute/impacts/bell.wav";
      case CHILDREN_CHEER -> "cute/player/cheer.wav";
      case CHILDREN_AWW -> "cute/player/aww.wav";
      case FAIRY_DUST_SMALL -> "cute/weapons/fairy-dust-small.wav";
      case FAIRY_DUST_BURST -> "cute/weapons/fairy-dust-burst.wav";
      case SQUEAKY_TOY -> "cute/weapons/squeak.wav";
      case CORK_OUT -> "cute/weapons/cork-out.wav";
      case CORK_IN -> "cute/weapons/cork-in.wav";
      case POUCH_RUSTLE_SHORT -> "cute/weapons/pouch-short.wav";
      case POUCH_RUSTLE_LONG -> "cute/weapons/pouch-long.wav";
      case RAIN_ON_WINDOW -> "ambience/rain-window.wav";
      case RAIN_OPEN -> "ambience/rain-open.wav";
      case WINDOW_SHATTER -> "ambience/window-shatter.wav";
      case WIND_CHIME -> "cute/ambience/wind-chime.wav";
      case NEON_HUM -> "ambience/neon-hum.wav";
      case NEON_FLICKER_1 -> "ambience/neon-flicker-01.wav";
      case NEON_FLICKER_2 -> "ambience/neon-flicker-02.wav";
      case DRIP_1 -> "ambience/drip-01.wav";
      case DRIP_2 -> "ambience/drip-02.wav";
      case DRIP_3 -> "ambience/drip-03.wav";
      case DRIP_4 -> "ambience/drip-04.wav";
      case PICKUP_PISTOL_ROUNDS -> "items/pistol-rounds.wav";
      case PICKUP_SHOTGUN_SHELLS -> "items/shotgun-shells.wav";
      case PICKUP_MEDIKIT -> "items/medikit.wav";
      case PICKUP_SHOTGUN -> "weapons/shotgun/switch.wav";
    };
  }

  static String urlOf(Sound sound) {
    return FOLDER + fileOf(sound);
  }
}
