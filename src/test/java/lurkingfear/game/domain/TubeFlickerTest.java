package lurkingfear.game.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

import java.util.Optional;
import org.junit.jupiter.api.Test;

class TubeFlickerTest {

  private static final Position ORIGIN = new Position(0, 0);
  private static final Heading NORTH = new Heading(new Angle(0));

  @Test
  void a_full_flicker_straight_ahead_flashes_wide_and_half_opaque_in_the_middle() {
    TubeFlicker flicker = flickerOf(SoundCue.at(Sound.NEON_FLICKER_1, tubeAt(0))).orElseThrow();

    assertThat(flicker.centerShare()).isEqualTo(0.5);
    assertThat(flicker.widthShare()).isCloseTo(0.6, within(1e-9));
    assertThat(flicker.opacity()).isCloseTo(0.5, within(1e-9));
  }

  @Test
  void a_quieter_flicker_is_narrower_and_fainter() {
    TubeFlicker flicker =
        flickerOf(SoundCue.at(Sound.NEON_FLICKER_1, tubeAt(0)).quieter(new Loudness(0.5)))
            .orElseThrow();

    assertThat(flicker.widthShare()).isCloseTo(0.4, within(1e-9));
    assertThat(flicker.opacity()).isCloseTo(0.25, within(1e-9));
  }

  @Test
  void a_flicker_slightly_behind_stays_on_the_edge_and_fades() {
    TubeFlicker flicker = flickerOf(SoundCue.at(Sound.NEON_FLICKER_1, tubeAt(100))).orElseThrow();

    assertThat(flicker.centerShare()).isEqualTo(1.0);
    assertThat(flicker.opacity()).isCloseTo(0.25, within(1e-9));
  }

  @Test
  void a_flicker_behind_does_not_flash() {
    assertThat(flickerOf(SoundCue.at(Sound.NEON_FLICKER_1, tubeAt(180)))).isEmpty();
  }

  @Test
  void a_flicker_behind_a_wall_does_not_flash() {
    assertThat(flickerOf(SoundCue.muffledAt(Sound.NEON_FLICKER_1, tubeAt(0)))).isEmpty();
  }

  @Test
  void a_sound_without_cracks_does_not_flash() {
    assertThat(flickerOf(SoundCue.at(Sound.NEON_HUM, tubeAt(0)))).isEmpty();
    assertThat(flickerOf(SoundCue.atListener(Sound.NEON_FLICKER_1))).isEmpty();
  }

  @Test
  void the_flash_follows_the_cracks_of_the_sound() {
    TubeFlicker flicker = flickerOf(SoundCue.at(Sound.NEON_FLICKER_2, tubeAt(0))).orElseThrow();

    assertThat(flicker.peaks()).isEqualTo(Sound.NEON_FLICKER_2.flickerPeaks());
  }

  private static Position tubeAt(double bearingDegrees) {
    return ORIGIN.ahead(new Angle(bearingDegrees), new Distance(2));
  }

  private static Optional<TubeFlicker> flickerOf(SoundCue cue) {
    return TubeFlicker.of(cue, ORIGIN, NORTH);
  }
}
