package lurkingfear.game.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

class EnemyCountTest {

  private static final EnemyCount ROLLED = new EnemyCount.Rolled();

  @Test
  void counts_up_to_the_most_of_the_size_and_then_rolls() {
    assertThat(new EnemyCount.Exact(0).next(EnemyKind.ZOMBIE, LevelSize.SMALL))
        .isEqualTo(new EnemyCount.Exact(1));
    assertThat(new EnemyCount.Exact(4).next(EnemyKind.ZOMBIE, LevelSize.SMALL))
        .isEqualTo(new EnemyCount.Exact(5));
    assertThat(new EnemyCount.Exact(5).next(EnemyKind.ZOMBIE, LevelSize.SMALL)).isEqualTo(ROLLED);
    assertThat(ROLLED.next(EnemyKind.ZOMBIE, LevelSize.SMALL)).isEqualTo(ROLLED);
  }

  @Test
  void counts_down_from_rolled_to_the_most_and_stays_at_zero() {
    assertThat(ROLLED.previous(EnemyKind.ZOMBIE, LevelSize.LARGE))
        .isEqualTo(new EnemyCount.Exact(15));
    assertThat(new EnemyCount.Exact(3).previous(EnemyKind.ZOMBIE, LevelSize.LARGE))
        .isEqualTo(new EnemyCount.Exact(2));
    assertThat(new EnemyCount.Exact(0).previous(EnemyKind.ZOMBIE, LevelSize.LARGE))
        .isEqualTo(new EnemyCount.Exact(0));
  }

  @Test
  void capping_lowers_only_counts_above_the_most() {
    assertThat(new EnemyCount.Exact(8).cappedTo(EnemyKind.ZOMBIE, LevelSize.SMALL))
        .isEqualTo(new EnemyCount.Exact(5));
    assertThat(new EnemyCount.Exact(3).cappedTo(EnemyKind.ZOMBIE, LevelSize.SMALL))
        .isEqualTo(new EnemyCount.Exact(3));
    assertThat(ROLLED.cappedTo(EnemyKind.ZOMBIE, LevelSize.SMALL)).isEqualTo(ROLLED);
  }

  @Test
  void an_exact_count_resolves_to_itself() {
    assertThat(
            new EnemyCount.Exact(3)
                .resolve(EnemyKind.ZOMBIE, LevelSize.MEDIUM, new FixedRandomness(0.9)))
        .isEqualTo(3);
  }

  @Test
  void a_rolled_count_lies_between_a_third_and_the_most() {
    assertThat(ROLLED.resolve(EnemyKind.ZOMBIE, LevelSize.MEDIUM, new FixedRandomness(0)))
        .isEqualTo(4);
    assertThat(ROLLED.resolve(EnemyKind.ZOMBIE, LevelSize.MEDIUM, new FixedRandomness(0.999)))
        .isEqualTo(10);
    assertThat(ROLLED.resolve(EnemyKind.ZOMBIE, LevelSize.SMALL, new FixedRandomness(0)))
        .isEqualTo(2);
    assertThat(ROLLED.resolve(EnemyKind.ZOMBIE, LevelSize.LARGE, new FixedRandomness(0.999)))
        .isEqualTo(15);
  }

  @Test
  void rejects_a_negative_count() {
    assertThatThrownBy(() -> new EnemyCount.Exact(-1)).isInstanceOf(IllegalArgumentException.class);
  }

  @Test
  void dogs_count_up_to_the_most_dogs_of_the_size_and_then_roll() {
    assertThat(new EnemyCount.Exact(1).next(EnemyKind.DOG, LevelSize.SMALL))
        .isEqualTo(new EnemyCount.Exact(2));
    assertThat(new EnemyCount.Exact(2).next(EnemyKind.DOG, LevelSize.SMALL)).isEqualTo(ROLLED);
    assertThat(ROLLED.previous(EnemyKind.DOG, LevelSize.LARGE)).isEqualTo(new EnemyCount.Exact(5));
    assertThat(new EnemyCount.Exact(3).cappedTo(EnemyKind.DOG, LevelSize.SMALL))
        .isEqualTo(new EnemyCount.Exact(2));
  }

  @Test
  void rolled_dogs_lie_between_a_third_and_the_most_dogs() {
    assertThat(ROLLED.resolve(EnemyKind.DOG, LevelSize.SMALL, new FixedRandomness(0))).isEqualTo(1);
    assertThat(ROLLED.resolve(EnemyKind.DOG, LevelSize.SMALL, new FixedRandomness(0.999)))
        .isEqualTo(2);
    assertThat(ROLLED.resolve(EnemyKind.DOG, LevelSize.MEDIUM, new FixedRandomness(0.999)))
        .isEqualTo(3);
    assertThat(ROLLED.resolve(EnemyKind.DOG, LevelSize.LARGE, new FixedRandomness(0))).isEqualTo(2);
  }
}
