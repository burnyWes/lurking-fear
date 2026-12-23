package lurkingfear.game.domain;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class RoundTimeTest {

  private final RoundTime time = RoundTime.startingAt(new Moment(1000));

  @Test
  void runs_with_the_clock() {
    assertThat(time.at(new Moment(4000))).isEqualTo(new Moment(4000));
    assertThat(time.isPaused()).isFalse();
  }

  @Test
  void stands_still_during_a_pause() {
    time.pause(new Moment(11_000));

    assertThat(time.isPaused()).isTrue();
    assertThat(time.at(new Moment(30_000))).isEqualTo(new Moment(11_000));
  }

  @Test
  void continues_after_the_pause_without_the_paused_time() {
    time.pause(new Moment(11_000));
    time.resume(new Moment(41_000));

    assertThat(time.isPaused()).isFalse();
    assertThat(time.at(new Moment(46_000))).isEqualTo(new Moment(16_000));
  }

  @Test
  void adds_up_several_pauses() {
    time.pause(new Moment(2000));
    time.resume(new Moment(3000));
    time.pause(new Moment(5000));
    time.resume(new Moment(7000));

    assertThat(time.at(new Moment(10_000))).isEqualTo(new Moment(7000));
  }

  @Test
  void pausing_twice_keeps_the_first_pause() {
    time.pause(new Moment(2000));
    time.pause(new Moment(5000));
    time.resume(new Moment(9000));

    assertThat(time.at(new Moment(9000))).isEqualTo(new Moment(2000));
  }

  @Test
  void resuming_a_running_time_changes_nothing() {
    time.resume(new Moment(5000));

    assertThat(time.at(new Moment(6000))).isEqualTo(new Moment(6000));
  }
}
