package lurkingfear.game.domain;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class MomentTest {

  @Test
  void moves_forward_by_a_duration() {
    assertThat(new Moment(1000).plus(new Milliseconds(500))).isEqualTo(new Moment(1500));
  }

  @Test
  void has_reached_earlier_and_equal_moments() {
    assertThat(new Moment(1000).hasReached(new Moment(999))).isTrue();
    assertThat(new Moment(1000).hasReached(new Moment(1000))).isTrue();
    assertThat(new Moment(1000).hasReached(new Moment(1001))).isFalse();
  }

  @Test
  void measures_time_since_an_earlier_moment() {
    assertThat(new Moment(4000).since(new Moment(1500))).isEqualTo(new Milliseconds(2500));
  }
}
