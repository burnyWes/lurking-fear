package lurkingfear.game.domain;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class SoundTest {

  @Test
  void the_short_flicker_cracks_once_after_50_milliseconds() {
    assertThat(Sound.NEON_FLICKER_1.flickerPeaks()).containsExactly(new Milliseconds(50));
  }

  @Test
  void the_long_flicker_cracks_three_times() {
    assertThat(Sound.NEON_FLICKER_2.flickerPeaks())
        .containsExactly(new Milliseconds(50), new Milliseconds(370), new Milliseconds(920));
  }

  @Test
  void other_sounds_do_not_flicker() {
    assertThat(Sound.PISTOL_SHOT.flickerPeaks()).isEmpty();
    assertThat(Sound.NEON_HUM.flickerPeaks()).isEmpty();
  }
}
