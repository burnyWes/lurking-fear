package lurkingfear.game.domain;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class ColorSchemeTest {

  @Test
  void toggling_switches_between_normal_and_inverted() {
    assertThat(ColorScheme.NORMAL.toggled()).isEqualTo(ColorScheme.INVERTED);
    assertThat(ColorScheme.INVERTED.toggled()).isEqualTo(ColorScheme.NORMAL);
  }
}
