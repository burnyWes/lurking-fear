package lurkingfear.game.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

class SafeViewTest {

  @Test
  void shows_between_none_and_all_three_set_numbers() {
    assertThat(new SafeView("Tresor", new Angle(0), 0).locked()).isZero();
    assertThat(new SafeView("Tresor", new Angle(0), 3).locked()).isEqualTo(3);
    assertThatThrownBy(() -> new SafeView("Tresor", new Angle(0), -1))
        .isInstanceOf(IllegalArgumentException.class);
    assertThatThrownBy(() -> new SafeView("Tresor", new Angle(0), 4))
        .isInstanceOf(IllegalArgumentException.class);
  }

  @Test
  void needs_a_heading() {
    assertThatThrownBy(() -> new SafeView(" ", new Angle(0), 0))
        .isInstanceOf(IllegalArgumentException.class);
  }
}
