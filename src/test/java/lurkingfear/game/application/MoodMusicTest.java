package lurkingfear.game.application;

import static org.assertj.core.api.Assertions.assertThat;

import lurkingfear.game.domain.Mood;
import lurkingfear.game.domain.Music;
import lurkingfear.game.domain.Volume;
import org.junit.jupiter.api.Test;

class MoodMusicTest {

  private final RecordingMusicPlayer heard = new RecordingMusicPlayer();
  private final MoodMusic music = new MoodMusic(heard);

  @Test
  void the_scary_mood_plays_the_requested_music() {
    music.play(Music.MENU);
    music.play(Music.GAME_OVER);

    assertThat(heard.calls()).containsExactly("play MENU", "play GAME_OVER");
  }

  @Test
  void the_cute_mood_starts_the_cute_music_instead() {
    music.tune(Mood.CUTE);

    music.play(Music.MENU);

    assertThat(heard.calls()).containsExactly("play CUTE");
  }

  @Test
  void the_cute_mood_keeps_playing_when_the_same_music_is_requested_again() {
    music.tune(Mood.CUTE);

    music.play(Music.MENU);
    music.play(Music.MENU);

    assertThat(heard.calls()).containsExactly("play CUTE");
  }

  @Test
  void the_cute_mood_plays_on_through_menu_briefing_and_level() {
    music.tune(Mood.CUTE);

    music.play(Music.MENU);
    music.play(Music.BRIEFING);
    music.play(Music.ARCADE);

    assertThat(heard.calls()).containsExactly("play CUTE");
  }

  @Test
  void the_scary_mood_plays_the_briefing_drone_before_the_level_music() {
    music.play(Music.MENU);
    music.play(Music.BRIEFING);
    music.play(Music.TUTORIAL);

    assertThat(heard.calls()).containsExactly("play MENU", "play BRIEFING", "play TUTORIAL");
  }

  @Test
  void the_drone_hums_on_from_the_results_into_the_next_briefing() {
    music.play(Music.ARCADE);
    music.play(Music.RESULTS);
    music.play(Music.BRIEFING);

    assertThat(heard.calls()).containsExactly("play ARCADE", "play BRIEFING");
  }

  @Test
  void the_cute_mood_starts_anew_after_falling_silent() {
    music.tune(Mood.CUTE);

    music.play(Music.ARCADE);
    music.play(Music.GAME_OVER);
    music.play(Music.MENU);

    assertThat(heard.calls()).containsExactly("play CUTE", "stop", "play CUTE");
  }

  @Test
  void the_cute_mood_falls_silent_instead_of_the_game_over_music() {
    music.tune(Mood.CUTE);

    music.play(Music.GAME_OVER);

    assertThat(heard.calls()).containsExactly("stop");
  }

  @Test
  void changing_the_mood_restarts_the_requested_music_in_the_new_mood() {
    music.play(Music.TUTORIAL);

    music.tune(Mood.CUTE);
    assertThat(heard.calls()).containsExactly("play TUTORIAL", "stop", "play CUTE");

    music.tune(Mood.SCARY);
    assertThat(heard.calls())
        .containsExactly("play TUTORIAL", "stop", "play CUTE", "stop", "play TUTORIAL");
  }

  @Test
  void tuning_to_the_same_mood_changes_nothing() {
    music.play(Music.MENU);

    music.tune(Mood.SCARY);

    assertThat(heard.calls()).containsExactly("play MENU");
  }

  @Test
  void tuning_without_requested_music_plays_nothing() {
    music.tune(Mood.CUTE);
    music.play(Music.MENU);
    music.stop();
    music.tune(Mood.SCARY);

    assertThat(heard.calls()).containsExactly("play CUTE", "stop");
  }

  @Test
  void muffling_and_volume_pass_through() {
    music.muffle();
    music.unmuffle();
    music.adjust(new Volume(40));

    assertThat(heard.calls()).containsExactly("muffle", "unmuffle");
    assertThat(heard.volume()).isEqualTo(new Volume(40));
  }
}
