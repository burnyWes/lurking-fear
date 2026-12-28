package lurkingfear.game.domain;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class DirectionStyleTest {

  @Test
  void toggling_switches_between_compass_and_relative() {
    assertThat(DirectionStyle.COMPASS.toggled()).isEqualTo(DirectionStyle.RELATIVE);
    assertThat(DirectionStyle.RELATIVE.toggled()).isEqualTo(DirectionStyle.COMPASS);
  }
}
