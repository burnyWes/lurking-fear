package lurkingfear.game.domain;

import java.util.Optional;

public enum Mood {
  SCARY,
  CUTE;

  public Mood toggled() {
    return this == SCARY ? CUTE : SCARY;
  }

  public Optional<Sound> voiceOf(Sound sound) {
    if (this == SCARY) {
      return Optional.of(sound);
    }
    return sound == Sound.PLAYER_HURT ? Optional.empty() : Optional.of(cuteVoiceOf(sound));
  }

  public Sound sample() {
    return this == SCARY ? Sound.ZOMBIE_MOAN_1 : Sound.UNICORN_NEIGH_1;
  }

  public Optional<Music> musicFor(Music requested) {
    if (this == SCARY) {
      return Optional.of(requested == Music.RESULTS ? Music.BRIEFING : requested);
    }
    return requested == Music.GAME_OVER || requested == Music.RESULTS
        ? Optional.empty()
        : Optional.of(Music.CUTE);
  }

  private static Sound cuteVoiceOf(Sound sound) {
    return switch (sound) {
      case ZOMBIE_SHUFFLE_1 -> Sound.UNICORN_HOOVES_1;
      case ZOMBIE_SHUFFLE_2 -> Sound.UNICORN_HOOVES_2;
      case ZOMBIE_MOAN_1 -> Sound.UNICORN_NEIGH_1;
      case ZOMBIE_MOAN_2 -> Sound.UNICORN_NEIGH_2;
      case ZOMBIE_MOAN_3 -> Sound.UNICORN_NEIGH_3;
      case ZOMBIE_MOAN_4 -> Sound.UNICORN_NEIGH_4;
      case ZOMBIE_DEATH -> Sound.UNICORN_SNORT;
      case ZOMBIE_BITE -> Sound.UNICORN_KISS;
      case DOG_PAWS_1 -> Sound.PUPPY_PAWS_1;
      case DOG_PAWS_2 -> Sound.PUPPY_PAWS_2;
      case DOG_GROWL_1 -> Sound.PUPPY_GRUMBLE_1;
      case DOG_GROWL_2 -> Sound.PUPPY_GRUMBLE_2;
      case DOG_GROWL_3 -> Sound.PUPPY_GRUMBLE_3;
      case DOG_BARK -> Sound.PUPPY_YAP;
      case DOG_YELP -> Sound.PUPPY_SQUEAL;
      case DOG_DEATH -> Sound.PUPPY_SIGH;
      case DOG_FALL -> Sound.PLUSH_THUMP;
      case BODY_IMPACT -> Sound.SOFT_POP;
      case WALL_IMPACT -> Sound.BELL_PLING;
      case HEADSHOT -> Sound.CHILDREN_CHEER;
      case PLAYER_DEATH -> Sound.CHILDREN_AWW;
      case PISTOL_SHOT -> Sound.FAIRY_DUST_SMALL;
      case SHOTGUN_SHOT -> Sound.FAIRY_DUST_BURST;
      case PISTOL_EMPTY, SHOTGUN_EMPTY -> Sound.SQUEAKY_TOY;
      case PISTOL_MAGAZINE_OUT, SHOTGUN_MAGAZINE_OUT -> Sound.CORK_OUT;
      case PISTOL_MAGAZINE_IN, SHOTGUN_MAGAZINE_IN -> Sound.CORK_IN;
      case PISTOL_SWITCH -> Sound.POUCH_RUSTLE_SHORT;
      case SHOTGUN_SWITCH -> Sound.POUCH_RUSTLE_LONG;
      case MENU_EDGE_LEFT -> Sound.MENU_EDGE_GLASS_LEFT;
      case MENU_EDGE_RIGHT -> Sound.MENU_EDGE_GLASS_RIGHT;
      case WINDOW_SHATTER -> Sound.WIND_CHIME;
      case PICKUP_PISTOL_ROUNDS,
          PICKUP_SHOTGUN_SHELLS,
          PICKUP_MEDIKIT,
          PICKUP_SHOTGUN,
          PLAYER_HEALED ->
          Sound.POUCH_RUSTLE_SHORT;
      default -> sound;
    };
  }
}
