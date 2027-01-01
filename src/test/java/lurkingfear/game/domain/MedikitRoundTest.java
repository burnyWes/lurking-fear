package lurkingfear.game.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;
import org.junit.jupiter.api.Test;

class MedikitRoundTest {

  private static final Moment START = new Moment(0);
  private static final Moment LATER = new Moment(5000);
  private static final Angle NORTH = new Angle(0);
  private static final Angle TOWARDS_THE_EXIT = new Angle(-135);

  @Test
  void a_medikit_heals_the_wounded_to_full_health() {
    Round round = nookWith(new PlayerHealth(1), 1);

    assertThat(round.useMedikit()).isEqualTo(MedikitUse.HEALED);

    assertThat(round.status(START).health()).isEqualTo(PlayerHealth.full());
    assertThat(round.status(START).medikits()).contains(0);
  }

  @Test
  void healing_sounds_at_the_listener() {
    assertThat(MedikitUse.HEALED.cues()).containsExactly(SoundCue.atListener(Sound.PLAYER_HEALED));
    assertThat(MedikitUse.UNHURT.cues()).isEmpty();
    assertThat(MedikitUse.NONE_CARRIED.cues()).isEmpty();
  }

  @Test
  void healing_stops_the_heartbeat() {
    Round round = nookWith(new PlayerHealth(1), 1);
    assertThat(sounds(round.advance(START, NORTH))).contains(Sound.HEARTBEAT);

    round.useMedikit();

    assertThat(sounds(round.advance(LATER, NORTH))).doesNotContain(Sound.HEARTBEAT);
  }

  @Test
  void the_unhurt_keep_their_medikit() {
    Round round = nookWith(PlayerHealth.full(), 1);

    assertThat(round.useMedikit()).isEqualTo(MedikitUse.UNHURT);

    assertThat(round.status(START).medikits()).contains(1);
  }

  @Test
  void without_a_medikit_nothing_heals() {
    Round round = nookWith(new PlayerHealth(2), 0);

    assertThat(round.useMedikit()).isEqualTo(MedikitUse.NONE_CARRIED);

    assertThat(round.status(START).health()).isEqualTo(new PlayerHealth(2));
  }

  @Test
  void a_finished_round_uses_no_medikit() {
    Round round = nookWith(new PlayerHealth(1), 1);
    round.startWalking(START, WalkDirection.FORWARD);
    Moment step = START;
    for (int frame = 0; frame < 100 && !round.isOver(); frame++) {
      step = step.plus(new Milliseconds(100));
      round.advance(step, TOWARDS_THE_EXIT);
    }
    assertThat(round.isOver()).isTrue();

    assertThatThrownBy(() -> round.useMedikit()).isInstanceOf(IllegalStateException.class);
  }

  private static List<Sound> sounds(List<SoundCue> cues) {
    return cues.stream().map(SoundCue::sound).toList();
  }

  private static Round nookWith(PlayerHealth health, int medikits) {
    Arena nook = Arena.drawn(List.of("0s", "0P", "E0"));
    Loadout carried =
        new Loadout(WeaponKind.PISTOL, 15, 0, health, Reserve.limited(0, 0), false, medikits);
    return Round.under(
        RoundRules.story(nook, List.of(), List.of(ChainLink.EXIT)),
        START,
        new FixedRandomness(0),
        carried);
  }
}
