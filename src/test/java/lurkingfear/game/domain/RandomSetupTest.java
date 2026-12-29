package lurkingfear.game.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

class RandomSetupTest {

  @Test
  void defaults_to_a_medium_level_with_three_zombies() {
    assertThat(RandomSetup.defaults())
        .isEqualTo(new RandomSetup(LevelSize.MEDIUM, new EnemyCount.Exact(3)));
  }

  @Test
  void a_smaller_size_caps_the_zombies() {
    RandomSetup eight = new RandomSetup(LevelSize.MEDIUM, new EnemyCount.Exact(8));

    assertThat(eight.withSmallerSize())
        .isEqualTo(new RandomSetup(LevelSize.SMALL, new EnemyCount.Exact(5)));
  }

  @Test
  void rolled_zombies_stay_rolled_whatever_the_size() {
    RandomSetup rolled = new RandomSetup(LevelSize.LARGE, new EnemyCount.Rolled());

    assertThat(rolled.withSmallerSize().zombies()).isEqualTo(new EnemyCount.Rolled());
    assertThat(rolled.withSmallerSize().withLargerSize()).isEqualTo(rolled);
  }

  @Test
  void more_and_fewer_zombies_follow_the_size() {
    RandomSetup five = new RandomSetup(LevelSize.SMALL, new EnemyCount.Exact(5));

    assertThat(five.withMoreZombies().zombies()).isEqualTo(new EnemyCount.Rolled());
    assertThat(five.withFewerZombies().zombies()).isEqualTo(new EnemyCount.Exact(4));
  }

  @Test
  void rejects_more_zombies_than_the_size_allows() {
    assertThatThrownBy(() -> new RandomSetup(LevelSize.SMALL, new EnemyCount.Exact(6)))
        .isInstanceOf(IllegalArgumentException.class);
  }

  @Test
  void starts_without_dogs() {
    assertThat(RandomSetup.defaults().dogs()).isEqualTo(new EnemyCount.Exact(0));
    assertThat(new RandomSetup(LevelSize.SMALL, new EnemyCount.Exact(2)).dogs())
        .isEqualTo(new EnemyCount.Exact(0));
  }

  @Test
  void more_and_fewer_dogs_follow_the_size() {
    RandomSetup two =
        new RandomSetup(LevelSize.SMALL, new EnemyCount.Exact(1), new EnemyCount.Exact(2));

    assertThat(two.withMoreDogs().dogs()).isEqualTo(new EnemyCount.Rolled());
    assertThat(two.withFewerDogs().dogs()).isEqualTo(new EnemyCount.Exact(1));
    assertThat(two.withMoreDogs().zombies()).isEqualTo(new EnemyCount.Exact(1));
  }

  @Test
  void a_smaller_size_caps_zombies_and_dogs_alike() {
    RandomSetup crowded =
        new RandomSetup(LevelSize.LARGE, new EnemyCount.Exact(12), new EnemyCount.Exact(5));

    assertThat(crowded.withSmallerSize())
        .isEqualTo(
            new RandomSetup(LevelSize.MEDIUM, new EnemyCount.Exact(10), new EnemyCount.Exact(3)));
  }

  @Test
  void rolls_the_dogs_within_the_size() {
    RandomSetup rolled =
        new RandomSetup(LevelSize.LARGE, new EnemyCount.Exact(0), new EnemyCount.Rolled());

    assertThat(rolled.rollDogs(new FixedRandomness(0))).isEqualTo(2);
    assertThat(rolled.rollDogs(new FixedRandomness(0.999))).isEqualTo(5);
  }

  @Test
  void rejects_more_dogs_than_the_size_allows() {
    assertThatThrownBy(() ->
            new RandomSetup(LevelSize.SMALL, new EnemyCount.Exact(0), new EnemyCount.Exact(3)))
        .isInstanceOf(IllegalArgumentException.class);
  }
}
