package lurkingfear.game.infrastructure.page;

import static org.assertj.core.api.Assertions.assertThat;

import lurkingfear.game.domain.Angle;
import org.junit.jupiter.api.Test;

class SafeDialTest {

  @Test
  void the_mark_turns_with_the_dial_and_no_numbers_are_drawn() {
    String drawn = SafeDial.drawn(new Angle(90), 0);

    assertThat(drawn).contains("rotate(90 100 100)").doesNotContain("<text");
  }

  @Test
  void one_notch_fills_for_each_set_number() {
    String drawn = SafeDial.drawn(new Angle(0), 2);

    assertThat(drawn.split("fill: var\\(--accent\\)", -1)).hasSize(3);
    assertThat(drawn.split("fill: none", -1)).hasSize(2);
  }
}
