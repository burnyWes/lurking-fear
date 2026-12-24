package lurkingfear.game.domain;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class SoundCueTest {

  @Test
  void placed_cue_comes_from_its_source() {
    Position source = new Position(1.5, 2.5);

    assertThat(SoundCue.at(Sound.ZOMBIE_DEATH, source).source()).contains(source);
  }

  @Test
  void changing_the_sound_keeps_the_source() {
    Position source = new Position(1.5, 2.5);

    assertThat(SoundCue.at(Sound.ZOMBIE_MOAN_1, source).withSound(Sound.UNICORN_NEIGH_1))
        .isEqualTo(SoundCue.at(Sound.UNICORN_NEIGH_1, source));
    assertThat(SoundCue.atListener(Sound.PISTOL_SHOT).withSound(Sound.FAIRY_DUST_SMALL))
        .isEqualTo(SoundCue.atListener(Sound.FAIRY_DUST_SMALL));
  }

  @Test
  void listener_cue_has_no_source_in_the_arena() {
    assertThat(SoundCue.atListener(Sound.PISTOL_SHOT).source()).isEmpty();
  }
}
