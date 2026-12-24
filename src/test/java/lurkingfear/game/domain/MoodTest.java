package lurkingfear.game.domain;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class MoodTest {

  @Test
  void toggling_switches_between_scary_and_cute() {
    assertThat(Mood.SCARY.toggled()).isEqualTo(Mood.CUTE);
    assertThat(Mood.CUTE.toggled()).isEqualTo(Mood.SCARY);
  }

  @ParameterizedTest
  @EnumSource(Music.class)
  void the_scary_mood_plays_the_requested_music(Music requested) {
    assertThat(Mood.SCARY.musicFor(requested)).contains(requested);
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
}
