package lurkingfear.game.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

class DamageTest {

  @Test
  void takes_at_least_one_life_point() {
    assertThatThrownBy(() -> new Damage(0)).isInstanceOf(IllegalArgumentException.class);
  }

  @Test
  void keeps_its_life_points() {
    assertThat(new Damage(3).lifePoints()).isEqualTo(3);
  }
}
