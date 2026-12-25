package lurkingfear.game.domain;

import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

import java.util.Optional;
import org.junit.jupiter.api.Test;

class ButtonTest {

  @Test
  void rejects_a_blank_label() {
    assertThatIllegalArgumentException().isThrownBy(() -> new Button(" ", Optional.empty()));
  }

  @Test
  void rejects_a_blank_value() {
    assertThatIllegalArgumentException().isThrownBy(() -> new Button("Musik", Optional.of("")));
  }
}
