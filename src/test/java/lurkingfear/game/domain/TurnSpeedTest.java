package lurkingfear.game.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

import org.junit.jupiter.api.Test;

class TurnSpeedTest {

  @Test
  void the_standard_is_ninety_degrees_per_second() {
    assertThat(TurnSpeed.standard()).isEqualTo(new TurnSpeed(90));
  }

  @Test
  void fast_is_three_times_as_fast() {
    assertThat(TurnSpeed.standard().fastDegreesPerSecond()).isEqualTo(270);
  }

  @Test
  void moves_in_steps_of_fifteen() {
    assertThat(TurnSpeed.standard().faster()).isEqualTo(new TurnSpeed(105));
    assertThat(TurnSpeed.standard().slower()).isEqualTo(new TurnSpeed(75));
    assertThatIllegalArgumentException().isThrownBy(() -> new TurnSpeed(100));
  }

  @Test
  void stays_within_forty_five_and_one_hundred_eighty() {
    assertThat(new TurnSpeed(180).faster()).isEqualTo(new TurnSpeed(180));
    assertThat(new TurnSpeed(45).slower()).isEqualTo(new TurnSpeed(45));
    assertThatIllegalArgumentException().isThrownBy(() -> new TurnSpeed(30));
    assertThatIllegalArgumentException().isThrownBy(() -> new TurnSpeed(195));
  }

  @Test
  void half_a_second_turns_half_the_speed() {
    assertThat(TurnSpeed.standard().angleAfter(new Milliseconds(500), false))
        .isEqualTo(new Angle(45));
    assertThat(TurnSpeed.standard().angleAfter(new Milliseconds(500), true))
        .isEqualTo(new Angle(135));
  }
}
