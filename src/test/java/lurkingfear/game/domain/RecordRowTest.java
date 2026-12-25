package lurkingfear.game.domain;

import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

import org.junit.jupiter.api.Test;

class RecordRowTest {

  @Test
  void rejects_a_blank_label() {
    assertThatIllegalArgumentException().isThrownBy(() -> new RecordRow(" ", "12"));
  }

  @Test
  void rejects_a_blank_value() {
    assertThatIllegalArgumentException().isThrownBy(() -> new RecordRow("Zombies", ""));
  }
}
