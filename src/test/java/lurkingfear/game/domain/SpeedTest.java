package lurkingfear.game.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

class SpeedTest {

  @Test
  void rejects_negative_meters_per_second() {
    assertThatThrownBy(() -> new Speed(-0.1)).isInstanceOf(IllegalArgumentException.class);
  }

  @Test
  void covers_two_meters_in_a_tenth_of_a_second_at_twenty_meters_per_second() {
    assertThat(new Speed(20).over(new Milliseconds(100))).isEqualTo(new Distance(2));
  }

  @Test
  void only_no_speed_at_all_stands_still() {
    assertThat(new Speed(0).isStationary()).isTrue();
    assertThat(new Speed(0.5).isStationary()).isFalse();
  }
}
