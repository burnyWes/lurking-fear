package lurkingfear.game.domain;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

class RoundScreenTest {

  @Test
  void requires_a_player_status() {
    assertThatThrownBy(() -> new RoundScreen(null)).isInstanceOf(NullPointerException.class);
  }
}
