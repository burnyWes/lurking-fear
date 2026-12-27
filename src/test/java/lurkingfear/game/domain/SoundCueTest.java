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

  @Test
  void a_muffled_cue_stays_muffled_when_its_sound_changes() {
    Position source = new Position(8.5, 9.5);

    assertThat(SoundCue.muffledAt(Sound.ZOMBIE_MOAN_1, source).withSound(Sound.UNICORN_NEIGH_1))
        .isEqualTo(SoundCue.muffledAt(Sound.UNICORN_NEIGH_1, source));
    assertThat(SoundCue.at(Sound.ZOMBIE_MOAN_1, source).behindWall())
        .isEqualTo(SoundCue.muffledAt(Sound.ZOMBIE_MOAN_1, source));
    assertThat(SoundCue.at(Sound.ZOMBIE_MOAN_1, source).muffled()).isFalse();
  }

  @Test
  void the_cute_mood_keeps_a_muffled_cue_muffled() {
    SoundCue moan = SoundCue.muffledAt(Sound.ZOMBIE_MOAN_2, new Position(8.5, 9.5));

    assertThat(Mood.CUTE.voiceOf(moan.sound()).map(moan::withSound))
        .contains(SoundCue.muffledAt(Sound.UNICORN_NEIGH_2, new Position(8.5, 9.5)));
  }
}
