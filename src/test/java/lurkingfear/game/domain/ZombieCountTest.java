package lurkingfear.game.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

class ZombieCountTest {

  private static final ZombieCount ROLLED = new ZombieCount.Rolled();

  @Test
  void counts_up_to_the_most_of_the_size_and_then_rolls() {
    assertThat(new ZombieCount.Exact(0).next(LevelSize.SMALL)).isEqualTo(new ZombieCount.Exact(1));
    assertThat(new ZombieCount.Exact(4).next(LevelSize.SMALL)).isEqualTo(new ZombieCount.Exact(5));
    assertThat(new ZombieCount.Exact(5).next(LevelSize.SMALL)).isEqualTo(ROLLED);
    assertThat(ROLLED.next(LevelSize.SMALL)).isEqualTo(ROLLED);
  }

  @Test
  void counts_down_from_rolled_to_the_most_and_stays_at_zero() {
    assertThat(ROLLED.previous(LevelSize.LARGE)).isEqualTo(new ZombieCount.Exact(15));
    assertThat(new ZombieCount.Exact(3).previous(LevelSize.LARGE))
        .isEqualTo(new ZombieCount.Exact(2));
    assertThat(new ZombieCount.Exact(0).previous(LevelSize.LARGE))
        .isEqualTo(new ZombieCount.Exact(0));
  }

  @Test
  void capping_lowers_only_counts_above_the_most() {
    assertThat(new ZombieCount.Exact(8).cappedTo(LevelSize.SMALL))
        .isEqualTo(new ZombieCount.Exact(5));
    assertThat(new ZombieCount.Exact(3).cappedTo(LevelSize.SMALL))
        .isEqualTo(new ZombieCount.Exact(3));
    assertThat(ROLLED.cappedTo(LevelSize.SMALL)).isEqualTo(ROLLED);
  }

  @Test
  void an_exact_count_resolves_to_itself() {
    assertThat(new ZombieCount.Exact(3).resolve(LevelSize.MEDIUM, new FixedRandomness(0.9)))
        .isEqualTo(3);
  }

  @Test
  void a_rolled_count_lies_between_a_third_and_the_most() {
    assertThat(ROLLED.resolve(LevelSize.MEDIUM, new FixedRandomness(0))).isEqualTo(4);
    assertThat(ROLLED.resolve(LevelSize.MEDIUM, new FixedRandomness(0.999))).isEqualTo(10);
    assertThat(ROLLED.resolve(LevelSize.SMALL, new FixedRandomness(0))).isEqualTo(2);
    assertThat(ROLLED.resolve(LevelSize.LARGE, new FixedRandomness(0.999))).isEqualTo(15);
  }

  @Test
  void rejects_a_negative_count() {
    assertThatThrownBy(() -> new ZombieCount.Exact(-1))
        .isInstanceOf(IllegalArgumentException.class);
  }
}
