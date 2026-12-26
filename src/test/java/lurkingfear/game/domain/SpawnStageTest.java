package lurkingfear.game.domain;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.Optional;
import org.junit.jupiter.api.Test;

class SpawnStageTest {

  @Test
  void rejects_a_stage_without_a_place() {
    assertThatThrownBy(() -> new SpawnStage(Optional.empty(), 0, 0))
        .isInstanceOf(IllegalArgumentException.class);
  }

  @Test
  void rejects_negative_dogs() {
    assertThatThrownBy(() -> new SpawnStage(Optional.empty(), 2, -1))
        .isInstanceOf(IllegalArgumentException.class);
  }

  @Test
  void rejects_more_dogs_than_places() {
    assertThatThrownBy(() -> new SpawnStage(Optional.empty(), 2, 3))
        .isInstanceOf(IllegalArgumentException.class);
  }
}
