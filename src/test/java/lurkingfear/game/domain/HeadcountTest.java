package lurkingfear.game.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;
import org.junit.jupiter.api.Test;

class HeadcountTest {

  private static final Moment NOW = new Moment(0);
  private static final Position SPOT = new Position(10, 19.5);
  private static final Randomness CHANCE = new FixedRandomness(0);

  @Test
  void counts_zombies_and_dogs_in_play_by_kind() {
    List<Enemy> inPlay =
        List.of(
            ZombieKind.arcade().appear(SPOT, NOW, CHANCE),
            DogKind.arcade().appear(SPOT, NOW, CHANCE),
            ZombieKind.arcade().appear(SPOT, NOW, CHANCE));

    assertThat(Headcount.of(inPlay)).isEqualTo(new Headcount(2, 1));
  }

  @Test
  void counts_nobody_in_an_empty_field() {
    assertThat(Headcount.of(List.of())).isEqualTo(new Headcount(0, 0));
  }

  @Test
  void sums_zombies_and_dogs_up() {
    assertThat(new Headcount(3, 2).total()).isEqualTo(5);
  }

  @Test
  void rejects_negative_counts() {
    assertThatThrownBy(() -> new Headcount(-1, 0)).isInstanceOf(IllegalArgumentException.class);
    assertThatThrownBy(() -> new Headcount(0, -1)).isInstanceOf(IllegalArgumentException.class);
  }
}
