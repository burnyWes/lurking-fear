package lurkingfear.game.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Optional;
import org.junit.jupiter.api.Test;

class ScreenSizeTest {

  private static final ScreenSize SCREEN = new ScreenSize(400, 800);

  @Test
  void the_top_quarter_ends_a_quarter_of_the_height_down() {
    assertThat(SCREEN.isInTopQuarter(new TouchSample(200, 199, 0))).isTrue();
    assertThat(SCREEN.isInTopQuarter(new TouchSample(200, 200, 0))).isFalse();
  }

  @Test
  void a_screen_has_no_map_frame_by_default() {
    assertThat(SCREEN.mapFrame()).isEmpty();
    assertThat(SCREEN.mapFrameAt(new TouchSample(200, 400, 0))).isEmpty();
  }

  @Test
  void a_touch_inside_the_map_frame_finds_it() {
    ScreenArea frame = new ScreenArea(0, 100, 400, 400);
    ScreenSize withMap = new ScreenSize(400, 800, Optional.of(frame));

    assertThat(withMap.mapFrameAt(new TouchSample(200, 300, 0))).contains(frame);
    assertThat(withMap.mapFrameAt(new TouchSample(200, 700, 0))).isEmpty();
  }

  @Test
  void the_upper_half_ends_in_the_middle() {
    assertThat(SCREEN.isInUpperHalf(new TouchSample(200, 399, 0))).isTrue();
    assertThat(SCREEN.isInUpperHalf(new TouchSample(200, 400, 0))).isFalse();
  }

  @Test
  void the_bottom_quarter_starts_three_quarters_of_the_height_down() {
    assertThat(SCREEN.isInBottomQuarter(new TouchSample(200, 599, 0))).isFalse();
    assertThat(SCREEN.isInBottomQuarter(new TouchSample(200, 600, 0))).isTrue();
  }
}
