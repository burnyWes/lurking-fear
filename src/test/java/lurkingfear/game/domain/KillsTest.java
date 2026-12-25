package lurkingfear.game.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.Map;
import org.junit.jupiter.api.Test;

class KillsTest {

  @Test
  void counts_nothing_at_first() {
    assertThat(Kills.none().total()).isZero();
    assertThat(Kills.none().countOf(EnemyKind.ZOMBIE)).isZero();
    assertThat(Kills.none().countedKinds()).isEmpty();
  }

  @Test
  void counts_each_kind_and_sums_them_up() {
    Kills kills = Kills.none().plus(EnemyKind.DOG).plus(EnemyKind.ZOMBIE).plus(EnemyKind.DOG, 2);

    assertThat(kills.countOf(EnemyKind.DOG)).isEqualTo(3);
    assertThat(kills.countOf(EnemyKind.ZOMBIE)).isEqualTo(1);
    assertThat(kills.total()).isEqualTo(4);
  }

  @Test
  void lists_the_most_killed_kind_first() {
    Kills kills = Kills.none().plus(EnemyKind.ZOMBIE, 2).plus(EnemyKind.DOG, 5);

    assertThat(kills.countedKinds()).containsExactly(EnemyKind.DOG, EnemyKind.ZOMBIE);
  }

  @Test
  void lists_zombies_before_dogs_when_as_many_fell() {
    Kills kills = Kills.none().plus(EnemyKind.DOG, 2).plus(EnemyKind.ZOMBIE, 2);

    assertThat(kills.countedKinds()).containsExactly(EnemyKind.ZOMBIE, EnemyKind.DOG);
  }

  @Test
  void leaves_out_kinds_without_kills() {
    Kills kills = Kills.none().plus(EnemyKind.DOG, 0).plus(EnemyKind.ZOMBIE, 1);

    assertThat(kills.countedKinds()).containsExactly(EnemyKind.ZOMBIE);
    assertThat(kills).isEqualTo(Kills.none().plus(EnemyKind.ZOMBIE));
  }

  @Test
  void rejects_negative_kills() {
    assertThatThrownBy(() -> new Kills(Map.of(EnemyKind.DOG, -1)))
        .isInstanceOf(IllegalArgumentException.class);
  }
}
