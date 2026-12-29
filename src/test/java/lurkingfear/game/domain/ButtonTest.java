package lurkingfear.game.domain;

import static org.assertj.core.api.Assertions.assertThat;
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

  @Test
  void a_labeled_button_has_no_neighbours() {
    assertThat(Button.labeled("Optionen").edges()).isEqualTo(MenuEdges.NONE);
  }

  @Test
  void takes_over_the_neighbours_of_its_item() {
    MenuEdges both = new MenuEdges(true, true);

    Button button = new Button("Musik", Optional.of("80 %")).withEdges(both);

    assertThat(button.edges()).isEqualTo(both);
    assertThat(button.label()).isEqualTo("Musik");
    assertThat(button.value()).contains("80 %");
  }
}
