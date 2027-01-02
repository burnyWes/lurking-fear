package lurkingfear.game.domain;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

class MoodTest {

  @Test
  void toggling_switches_between_scary_and_cute() {
    assertThat(Mood.SCARY.toggled()).isEqualTo(Mood.CUTE);
    assertThat(Mood.CUTE.toggled()).isEqualTo(Mood.SCARY);
  }

  @ParameterizedTest
  @EnumSource(Sound.class)
  void the_scary_mood_voices_every_sound_as_it_is(Sound sound) {
    assertThat(Mood.SCARY.voiceOf(sound)).contains(sound);
  }

  @ParameterizedTest
  @CsvSource({
    "ZOMBIE_SHUFFLE_1, UNICORN_HOOVES_1",
    "ZOMBIE_SHUFFLE_2, UNICORN_HOOVES_2",
    "ZOMBIE_MOAN_1, UNICORN_NEIGH_1",
    "ZOMBIE_MOAN_2, UNICORN_NEIGH_2",
    "ZOMBIE_MOAN_3, UNICORN_NEIGH_3",
    "ZOMBIE_MOAN_4, UNICORN_NEIGH_4",
    "ZOMBIE_DEATH, UNICORN_SNORT",
    "ZOMBIE_BITE, UNICORN_KISS",
    "BODY_IMPACT, SOFT_POP",
    "WALL_IMPACT, BELL_PLING",
    "HEADSHOT, CHILDREN_CHEER",
    "PLAYER_DEATH, CHILDREN_AWW",
    "PISTOL_SHOT, FAIRY_DUST_SMALL",
    "SHOTGUN_SHOT, FAIRY_DUST_BURST",
    "PISTOL_EMPTY, SQUEAKY_TOY",
    "SHOTGUN_EMPTY, SQUEAKY_TOY",
    "PISTOL_MAGAZINE_OUT, CORK_OUT",
    "SHOTGUN_MAGAZINE_OUT, CORK_OUT",
    "PISTOL_MAGAZINE_IN, CORK_IN",
    "SHOTGUN_MAGAZINE_IN, CORK_IN",
    "PISTOL_SWITCH, POUCH_RUSTLE_SHORT",
    "SHOTGUN_SWITCH, POUCH_RUSTLE_LONG",
    "DOG_PAWS_1, PUPPY_PAWS_1",
    "DOG_PAWS_2, PUPPY_PAWS_2",
    "DOG_GROWL_1, PUPPY_GRUMBLE_1",
    "DOG_GROWL_2, PUPPY_GRUMBLE_2",
    "DOG_GROWL_3, PUPPY_GRUMBLE_3",
    "DOG_BARK, PUPPY_YAP",
    "DOG_YELP, PUPPY_SQUEAL",
    "DOG_DEATH, PUPPY_SIGH",
    "DOG_FALL, PLUSH_THUMP",
    "WINDOW_SHATTER, WIND_CHIME",
    "MENU_EDGE_LEFT, MENU_EDGE_GLASS_LEFT",
    "MENU_EDGE_RIGHT, MENU_EDGE_GLASS_RIGHT"
  })
  void the_cute_mood_voices_the_zombie_world_cutely(Sound scary, Sound cute) {
    assertThat(Mood.CUTE.voiceOf(scary)).contains(cute);
  }

  @ParameterizedTest
  @EnumSource(
      value = Sound.class,
      names = {
        "MENU_SELECT",
        "MENU_UNSELECT",
        "MENU_OPEN",
        "MENU_CLOSE",
        "MAP_ZOOM_IN",
        "ZOMBIE_FALL",
        "ZOMBIE_RISE",
        "ZOMBIE_SHOVE",
        "HEARTBEAT",
        "AIM_CRITICAL_ON",
        "AIM_CRITICAL_OFF",
        "AIM_HIT_ON",
        "AIM_HIT_OFF",
        "UNICORN_NEIGH_1",
        "FAIRY_DUST_SMALL"
      })
  void the_cute_mood_keeps_menu_landing_heartbeat_aim_assist_and_its_own_sounds(Sound sound) {
    assertThat(Mood.CUTE.voiceOf(sound)).contains(sound);
  }

  @Test
  void the_cute_mood_lets_the_open_rain_pour_in_as_it_is() {
    assertThat(Mood.CUTE.voiceOf(Sound.RAIN_OPEN)).contains(Sound.RAIN_OPEN);
  }

  @Test
  void the_cute_mood_leaves_the_hurt_player_silent_so_only_the_kiss_is_heard() {
    assertThat(Mood.CUTE.voiceOf(Sound.PLAYER_HURT)).isEmpty();
  }

  @Test
  void the_cute_mood_rustles_the_pouch_when_healing() {
    assertThat(Mood.CUTE.voiceOf(Sound.PLAYER_HEALED)).contains(Sound.POUCH_RUSTLE_SHORT);
    assertThat(Mood.SCARY.voiceOf(Sound.PLAYER_HEALED)).contains(Sound.PLAYER_HEALED);
  }

  @Test
  void the_sample_is_a_neigh_when_cute_and_a_moan_when_scary() {
    assertThat(Mood.CUTE.sample()).isEqualTo(Sound.UNICORN_NEIGH_1);
    assertThat(Mood.SCARY.sample()).isEqualTo(Sound.ZOMBIE_MOAN_1);
  }

  @ParameterizedTest
  @EnumSource(value = Music.class, mode = EnumSource.Mode.EXCLUDE, names = "RESULTS")
  void the_scary_mood_plays_the_requested_music(Music requested) {
    assertThat(Mood.SCARY.musicFor(requested)).contains(requested);
  }

  @Test
  void the_scary_mood_hums_the_briefing_drone_on_the_results() {
    assertThat(Mood.SCARY.musicFor(Music.RESULTS)).contains(Music.BRIEFING);
  }

  @Test
  void the_cute_mood_stays_silent_on_the_results() {
    assertThat(Mood.CUTE.musicFor(Music.RESULTS)).isEmpty();
  }

  @ParameterizedTest
  @EnumSource(
      value = Music.class,
      names = {"MENU", "TUTORIAL", "ARCADE"})
  void the_cute_mood_plays_the_cute_music_instead(Music requested) {
    assertThat(Mood.CUTE.musicFor(requested)).contains(Music.CUTE);
  }

  @Test
  void the_cute_mood_has_no_game_over_music() {
    assertThat(Mood.CUTE.musicFor(Music.GAME_OVER)).isEmpty();
  }

  @Test
  void the_cute_mood_keeps_the_loudness_of_a_cue() {
    SoundCue moan =
        SoundCue.at(Sound.ZOMBIE_MOAN_1, new Position(8.5, 9.5)).quieter(new Loudness(0.3));

    assertThat(Mood.CUTE.voiceOf(moan.sound()).map(moan::withSound).orElseThrow().loudness())
        .isEqualTo(new Loudness(0.3));
  }

  @Test
  void flickers_and_drips_sound_the_same_in_the_cute_mood() {
    assertThat(Sound.NEON_FLICKERS)
        .allSatisfy(sound -> assertThat(Mood.CUTE.voiceOf(sound)).contains(sound));
    assertThat(Sound.DRIPS)
        .allSatisfy(sound -> assertThat(Mood.CUTE.voiceOf(sound)).contains(sound));
  }
}
