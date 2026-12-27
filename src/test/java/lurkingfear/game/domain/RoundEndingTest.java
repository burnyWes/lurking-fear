package lurkingfear.game.domain;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class RoundEndingTest {

  @Test
  void a_cleared_round_sums_up_at_once() {
    assertThat(RoundEnding.CLEARED.statisticsPause()).isEqualTo(new Milliseconds(0));
  }

  @Test
  void a_killed_player_hears_the_death_scream_for_three_seconds_first() {
    assertThat(RoundEnding.PLAYER_KILLED.statisticsPause()).isEqualTo(new Milliseconds(3000));
  }

  @Test
  void the_statistics_follow_at_once_when_the_exit_is_reached() {
    assertThat(RoundEnding.EXIT_REACHED.statisticsPause()).isEqualTo(new Milliseconds(0));
  }
}
