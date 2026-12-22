package lurkingfear.game.domain;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

class TileTest {

  @Test
  void rejects_negative_coordinates() {
    assertThatThrownBy(() -> new Tile(-1, 0)).isInstanceOf(IllegalArgumentException.class);
    assertThatThrownBy(() -> new Tile(0, -1)).isInstanceOf(IllegalArgumentException.class);
  }
}
