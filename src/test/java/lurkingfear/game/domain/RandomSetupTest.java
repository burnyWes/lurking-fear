package lurkingfear.game.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

class RandomSetupTest {

  @Test
  void defaults_to_a_medium_level_with_three_zombies() {
    assertThat(RandomSetup.defaults())
        .isEqualTo(new RandomSetup(LevelSize.MEDIUM, new ZombieCount.Exact(3)));
  }

  @Test
  void a_smaller_size_caps_the_zombies() {
    RandomSetup eight = new RandomSetup(LevelSize.MEDIUM, new ZombieCount.Exact(8));

    assertThat(eight.withSmallerSize())
        .isEqualTo(new RandomSetup(LevelSize.SMALL, new ZombieCount.Exact(5)));
  }

  @Test
  void rolled_zombies_stay_rolled_whatever_the_size() {
    RandomSetup rolled = new RandomSetup(LevelSize.LARGE, new ZombieCount.Rolled());

    assertThat(rolled.withSmallerSize().zombies()).isEqualTo(new ZombieCount.Rolled());
    assertThat(rolled.withSmallerSize().withLargerSize()).isEqualTo(rolled);
  }

  @Test
  void more_and_fewer_zombies_follow_the_size() {
    RandomSetup five = new RandomSetup(LevelSize.SMALL, new ZombieCount.Exact(5));

    assertThat(five.withMoreZombies().zombies()).isEqualTo(new ZombieCount.Rolled());
    assertThat(five.withFewerZombies().zombies()).isEqualTo(new ZombieCount.Exact(4));
  }

  @Test
  void rejects_more_zombies_than_the_size_allows() {
    assertThatThrownBy(() -> new RandomSetup(LevelSize.SMALL, new ZombieCount.Exact(6)))
        .isInstanceOf(IllegalArgumentException.class);
  }
}
