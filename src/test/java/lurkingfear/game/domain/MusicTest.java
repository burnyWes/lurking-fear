package lurkingfear.game.domain;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class MusicTest {

  @Test
  void only_the_game_over_music_plays_just_once() {
    assertThat(Music.MENU.loops()).isTrue();
    assertThat(Music.TUTORIAL.loops()).isTrue();
    assertThat(Music.ARCADE.loops()).isTrue();
    assertThat(Music.CUTE.loops()).isTrue();
    assertThat(Music.BRIEFING.loops()).isTrue();
    assertThat(Music.RESULTS.loops()).isTrue();
    assertThat(Music.GAME_OVER.loops()).isFalse();
  }
}
