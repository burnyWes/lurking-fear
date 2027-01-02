package lurkingfear.game.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

class NearnessTest {

  @Test
  void a_nearness_below_none_or_above_full_is_rejected() {
    assertThatThrownBy(() -> new Nearness(-0.1)).isInstanceOf(IllegalArgumentException.class);
    assertThatThrownBy(() -> new Nearness(1.1)).isInstanceOf(IllegalArgumentException.class);
  }

  @Test
  void the_loudness_is_the_square_of_the_nearness() {
    assertThat(new Nearness(0.5).loudness()).isEqualTo(new Loudness(0.25));
  }

  @Test
  void only_no_nearness_is_none() {
    assertThat(Nearness.NONE.isNone()).isTrue();
    assertThat(Nearness.FULL.isNone()).isFalse();
  }
}
