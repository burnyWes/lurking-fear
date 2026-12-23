package lurkingfear.game.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

class VolumeTest {

  @Test
  void lies_between_zero_and_one_hundred_percent() {
    assertThatThrownBy(() -> new Volume(-10)).isInstanceOf(IllegalArgumentException.class);
    assertThatThrownBy(() -> new Volume(110)).isInstanceOf(IllegalArgumentException.class);
  }

  @Test
  void moves_in_steps_of_ten_percent() {
    assertThatThrownBy(() -> new Volume(55)).isInstanceOf(IllegalArgumentException.class);
    assertThat(new Volume(50).louder()).isEqualTo(new Volume(60));
    assertThat(new Volume(50).quieter(Volume.SILENT)).isEqualTo(new Volume(40));
  }

  @Test
  void stops_at_one_hundred_percent() {
    assertThat(Volume.FULL.louder()).isEqualTo(Volume.FULL);
  }

  @Test
  void stops_at_the_floor() {
    assertThat(new Volume(20).quieter(new Volume(20))).isEqualTo(new Volume(20));
    assertThat(Volume.SILENT.quieter(Volume.SILENT)).isEqualTo(Volume.SILENT);
  }

  @Test
  void is_a_fraction_for_the_gain() {
    assertThat(new Volume(50).fraction()).isEqualTo(0.5);
    assertThat(Volume.FULL.fraction()).isEqualTo(1.0);
  }
}
