package lurkingfear.game.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

class ZombieRevivalTest {

  private static final Milliseconds TEN_SECONDS = new Milliseconds(10_000);
  private static final Milliseconds TWO_MINUTES = new Milliseconds(120_000);

  private static ZombieRevival revival(double chance) {
    return new ZombieRevival(chance, TEN_SECONDS, TWO_MINUTES, 2, 1, 4);
  }

  @Test
  void in_the_maze_a_third_of_the_zombies_rise_after_ten_seconds_to_two_minutes_at_most_twice() {
    ZombieRevival maze = ZombieRevival.inTheMaze();

    assertThat(maze.chance()).isEqualTo(0.3);
    assertThat(maze.shortestDelay()).isEqualTo(TEN_SECONDS);
    assertThat(maze.longestDelay()).isEqualTo(TWO_MINUTES);
    assertThat(maze.mostRisings()).isEqualTo(2);
    assertThat(maze.fewestHitsAfterRising()).isEqualTo(1);
    assertThat(maze.mostHitsAfterRising()).isEqualTo(4);
  }

  @Test
  void in_the_maze_a_roll_below_three_tenths_lets_the_zombie_rise() {
    ZombieRevival maze = ZombieRevival.inTheMaze();

    assertThat(maze.allowsRisingAfter(0, ShotOutcome.HIT, new FixedRandomness(0.29))).isTrue();
    assertThat(maze.allowsRisingAfter(0, ShotOutcome.HIT, new FixedRandomness(0.3))).isFalse();
  }

  @Test
  void in_the_maze_the_zombie_lies_from_ten_seconds_to_just_under_two_minutes() {
    ZombieRevival maze = ZombieRevival.inTheMaze();

    assertThat(maze.delay(new FixedRandomness(0))).isEqualTo(TEN_SECONDS);
    assertThat(maze.delay(new FixedRandomness(0.9999)))
        .isEqualTo(new Milliseconds(119_989))
        .matches(delay -> delay.isShorterThan(TWO_MINUTES));
  }

  @Test
  void a_critical_shot_never_lets_it_rise() {
    assertThat(revival(1.0).allowsRisingAfter(0, ShotOutcome.CRITICAL, new FixedRandomness(0)))
        .isFalse();
  }

  @Test
  void a_zombie_that_has_risen_as_often_as_allowed_stays_down() {
    ZombieRevival twice = revival(1.0);

    assertThat(twice.allowsRisingAfter(1, ShotOutcome.HIT, new FixedRandomness(0))).isTrue();
    assertThat(twice.allowsRisingAfter(2, ShotOutcome.HIT, new FixedRandomness(0))).isFalse();
  }

  @Test
  void the_roll_below_the_chance_lets_it_rise() {
    ZombieRevival third = revival(0.3);

    assertThat(third.allowsRisingAfter(0, ShotOutcome.HIT, new FixedRandomness(0.29))).isTrue();
    assertThat(third.allowsRisingAfter(0, ShotOutcome.HIT, new FixedRandomness(0.3))).isFalse();
  }

  @Test
  void waits_between_the_shortest_and_the_longest_delay() {
    assertThat(revival(1.0).delay(new FixedRandomness(0))).isEqualTo(TEN_SECONDS);
    assertThat(revival(1.0).delay(new FixedRandomness(0.5))).isEqualTo(new Milliseconds(65_000));
  }

  @Test
  void rises_with_one_to_four_life_points() {
    assertThat(revival(1.0).lifePointsAfterRising(new FixedRandomness(0))).isEqualTo(1);
    assertThat(revival(1.0).lifePointsAfterRising(new FixedRandomness(0.9999))).isEqualTo(4);
  }

  @Test
  void rejects_a_chance_outside_zero_to_one() {
    assertThatThrownBy(() -> revival(-0.1)).isInstanceOf(IllegalArgumentException.class);
    assertThatThrownBy(() -> revival(1.1)).isInstanceOf(IllegalArgumentException.class);
  }

  @Test
  void rejects_a_delay_span_running_backwards() {
    assertThatThrownBy(() -> new ZombieRevival(1.0, TWO_MINUTES, TEN_SECONDS, 2, 1, 4))
        .isInstanceOf(IllegalArgumentException.class);
  }

  @Test
  void rejects_a_negative_number_of_risings() {
    assertThatThrownBy(() -> new ZombieRevival(1.0, TEN_SECONDS, TWO_MINUTES, -1, 1, 4))
        .isInstanceOf(IllegalArgumentException.class);
  }

  @Test
  void rejects_rising_without_life_points() {
    assertThatThrownBy(() -> new ZombieRevival(1.0, TEN_SECONDS, TWO_MINUTES, 2, 0, 4))
        .isInstanceOf(IllegalArgumentException.class);
  }

  @Test
  void rejects_a_hit_span_running_backwards() {
    assertThatThrownBy(() -> new ZombieRevival(1.0, TEN_SECONDS, TWO_MINUTES, 2, 3, 2))
        .isInstanceOf(IllegalArgumentException.class);
  }
}
