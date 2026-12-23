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
  void listener_cue_has_no_source_in_the_arena() {
    assertThat(SoundCue.atListener(Sound.PISTOL_SHOT).source()).isEmpty();
  }
}
