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
  ZOMBIE_FALL,
  ZOMBIE_RISE,
  ZOMBIE_BITE,
  ZOMBIE_SHOVE,
  DOG_PAWS_1,
  DOG_PAWS_2,
  DOG_GROWL_1,
  DOG_GROWL_2,
  DOG_GROWL_3,
  DOG_BARK,
  DOG_YELP,
  DOG_DEATH,
  DOG_FALL,
  PLAYER_HURT,
  PLAYER_HEALED,
  PLAYER_DEATH,
  HEARTBEAT,
  PLAYER_STEP_1,
  PLAYER_STEP_2,
  PLAYER_STEP_3,
  WALL_BUMP,
  EXIT_PING,
  SAFE_TICK,
  SAFE_CLUNK,
  SAFE_LOCK,
  SAFE_RATTLE,
  SAFE_OPEN,
  AIM_CRITICAL_ON,
  AIM_CRITICAL_OFF,
  AIM_HIT_ON,
  AIM_HIT_OFF,
  WALL_IMPACT,
  PISTOL_SHOT,
  PISTOL_EMPTY,
  PISTOL_MAGAZINE_OUT,
  PISTOL_MAGAZINE_IN,
  PISTOL_SWITCH,
  SHOTGUN_SHOT,
  SHOTGUN_EMPTY,
  SHOTGUN_MAGAZINE_OUT,
  SHOTGUN_MAGAZINE_IN,
  SHOTGUN_SWITCH,
  MENU_SELECT,
  MENU_UNSELECT,
  MENU_OPEN,
  MENU_CLOSE,
  MENU_EDGE_LEFT,
  MENU_EDGE_RIGHT,
  MENU_EDGE_GLASS_LEFT,
  MENU_EDGE_GLASS_RIGHT,
  MAP_ZOOM_IN,
  MAP_ZOOM_OUT,
  UNICORN_HOOVES_1,
  UNICORN_HOOVES_2,
  UNICORN_NEIGH_1,
  UNICORN_NEIGH_2,
  UNICORN_NEIGH_3,
  UNICORN_NEIGH_4,
  UNICORN_SNORT,
  UNICORN_KISS,
  PUPPY_PAWS_1,
  PUPPY_PAWS_2,
  PUPPY_GRUMBLE_1,
  PUPPY_GRUMBLE_2,
  PUPPY_GRUMBLE_3,
  PUPPY_YAP,
  PUPPY_SQUEAL,
  PUPPY_SIGH,
  PLUSH_THUMP,
  SOFT_POP,
  BELL_PLING,
  CHILDREN_CHEER,
  CHILDREN_AWW,
  FAIRY_DUST_SMALL,
  FAIRY_DUST_BURST,
  SQUEAKY_TOY,
  CORK_OUT,
  CORK_IN,
  POUCH_RUSTLE_SHORT,
  POUCH_RUSTLE_LONG,
  RAIN_ON_WINDOW,
  RAIN_OPEN,
  WINDOW_SHATTER,
  WIND_CHIME,
  NEON_HUM,
  NEON_FLICKER_1,
  NEON_FLICKER_2,
  DRIP_1,
  DRIP_2,
  DRIP_3,
  DRIP_4,
  PICKUP_PISTOL_ROUNDS,
  PICKUP_SHOTGUN_SHELLS,
  PICKUP_MEDIKIT,
  PICKUP_SHOTGUN;

  public static final List<Sound> ZOMBIE_MOANS =
      List.of(ZOMBIE_MOAN_1, ZOMBIE_MOAN_2, ZOMBIE_MOAN_3, ZOMBIE_MOAN_4);

  public static final List<Sound> DOG_GROWLS = List.of(DOG_GROWL_1, DOG_GROWL_2, DOG_GROWL_3);

  public static final List<Sound> PLAYER_STEPS =
      List.of(PLAYER_STEP_1, PLAYER_STEP_2, PLAYER_STEP_3);

  public static final List<Sound> NEON_FLICKERS = List.of(NEON_FLICKER_1, NEON_FLICKER_2);

  public static final List<Sound> DRIPS = List.of(DRIP_1, DRIP_2, DRIP_3, DRIP_4);

  public List<Milliseconds> flickerPeaks() {
    return switch (this) {
      case NEON_FLICKER_1 -> List.of(new Milliseconds(50));
      case NEON_FLICKER_2 ->
          List.of(new Milliseconds(50), new Milliseconds(370), new Milliseconds(920));
      default -> List.of();
    };
  }

  public boolean comesFromCeiling() {
    return this == NEON_HUM || NEON_FLICKERS.contains(this);
  }

  public boolean isAimAssist() {
    return this == AIM_CRITICAL_ON
        || this == AIM_CRITICAL_OFF
        || this == AIM_HIT_ON
        || this == AIM_HIT_OFF;
  }

  public static final List<Sound> MENU_EDGES =
      List.of(MENU_EDGE_LEFT, MENU_EDGE_RIGHT, MENU_EDGE_GLASS_LEFT, MENU_EDGE_GLASS_RIGHT);

  public boolean isSynthesized() {
    return this == EXIT_PING || MENU_EDGES.contains(this);
  }

  public boolean followsItsSource() {
    return DOG_GROWLS.contains(this);
  }
}
