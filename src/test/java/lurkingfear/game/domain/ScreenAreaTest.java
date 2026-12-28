package lurkingfear.game.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

import org.junit.jupiter.api.Test;

class ScreenAreaTest {

  private final ScreenArea frame = new ScreenArea(20, 100, 360, 500);

  @Test
  void contains_touches_from_its_top_left_corner_up_to_its_far_edges() {
    assertThat(frame.contains(new TouchSample(20, 100, 0))).isTrue();
    assertThat(frame.contains(new TouchSample(379, 599, 0))).isTrue();
    assertThat(frame.contains(new TouchSample(380, 300, 0))).isFalse();
    assertThat(frame.contains(new TouchSample(200, 99, 0))).isFalse();
  }

  @Test
  void the_shorter_side_is_the_width_of_an_upright_frame() {
    assertThat(frame.shorterSide()).isEqualTo(360);
    assertThat(new ScreenArea(0, 0, 500, 200).shorterSide()).isEqualTo(200);
  }

  @Test
  void the_center_lies_in_the_middle() {
    assertThat(frame.center()).isEqualTo(new ScreenPoint(200, 350));
  }

  @Test
  void a_frame_needs_a_positive_size() {
    assertThatIllegalArgumentException().isThrownBy(() -> new ScreenArea(0, 0, 0, 10));
  }
}
