package lurkingfear.game.domain;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

class DistanceTest {

  @Test
  void rejects_negative_meters() {
    assertThatThrownBy(() -> new Distance(-0.1)).isInstanceOf(IllegalArgumentException.class);
  }
}
