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

  @Test
  void a_hard_side_cue_has_no_source_and_keeps_its_side() {
    SoundCue left = SoundCue.hardTo(Sound.MENU_EDGE_LEFT, Turn.LEFT);

    assertThat(left.source()).isEmpty();
    assertThat(left.side()).contains(Turn.LEFT);
    assertThat(left.withSound(Sound.MENU_EDGE_GLASS_LEFT).side()).contains(Turn.LEFT);
    assertThat(SoundCue.atListener(Sound.MENU_SELECT).side()).isEmpty();
  }

  @Test
  void menu_edge_hints_are_synthesized() {
    assertThat(Sound.MENU_EDGES).allSatisfy(sound -> assertThat(sound.isSynthesized()).isTrue());
    assertThat(Sound.EXIT_PING.isSynthesized()).isTrue();
    assertThat(Sound.MENU_SELECT.isSynthesized()).isFalse();
  }

  @Test
  void a_new_cue_sounds_at_full_loudness() {
    assertThat(SoundCue.at(Sound.DRIP_1, new Position(0.5, 9.5)).loudness())
        .isEqualTo(Loudness.FULL);
    assertThat(SoundCue.atListener(Sound.PISTOL_SHOT).loudness()).isEqualTo(Loudness.FULL);
    assertThat(SoundCue.muffledAt(Sound.DRIP_1, new Position(0.5, 9.5)).isQuieterThanFull())
        .isFalse();
  }

  @Test
  void a_quieter_cue_keeps_its_loudness_through_every_change() {
    Loudness half = new Loudness(0.5);
    SoundCue drip = SoundCue.at(Sound.DRIP_1, new Position(0.5, 9.5)).quieter(half);

    assertThat(drip.loudness()).isEqualTo(half);
    assertThat(drip.isQuieterThanFull()).isTrue();
    assertThat(drip.behindWall().loudness()).isEqualTo(half);
    assertThat(drip.followedBy(new Emitter(1)).loudness()).isEqualTo(half);
    assertThat(drip.withSound(Sound.DRIP_2).loudness()).isEqualTo(half);
  }
}
