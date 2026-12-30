package lurkingfear.game.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

class DialNumberTest {

  @Test
  void the_dial_runs_from_zero_to_thirty_nine() {
    assertThat(new DialNumber(0).value()).isZero();
    assertThat(new DialNumber(39).value()).isEqualTo(39);
    assertThatThrownBy(() -> new DialNumber(40)).isInstanceOf(IllegalArgumentException.class);
    assertThatThrownBy(() -> new DialNumber(-1)).isInstanceOf(IllegalArgumentException.class);
  }

  @Test
  void turning_runs_around_in_a_circle() {
    assertThat(new DialNumber(0).plus(-1)).isEqualTo(new DialNumber(39));
    assertThat(new DialNumber(39).plus(1)).isEqualTo(new DialNumber(0));
    assertThat(new DialNumber(5).plus(83)).isEqualTo(new DialNumber(8));
  }

  @Test
  void the_steps_between_two_numbers_take_the_shorter_way_around() {
    assertThat(new DialNumber(2).stepsTo(new DialNumber(7))).isEqualTo(5);
    assertThat(new DialNumber(7).stepsTo(new DialNumber(2))).isEqualTo(5);
    assertThat(new DialNumber(38).stepsTo(new DialNumber(1))).isEqualTo(3);
  }

  @Test
  void each_number_turns_the_mark_by_nine_degrees() {
    assertThat(new DialNumber(0).mark()).isEqualTo(new Angle(0));
    assertThat(new DialNumber(1).mark()).isEqualTo(new Angle(9));
    assertThat(new DialNumber(30).mark()).isEqualTo(new Angle(270));
  }
}
