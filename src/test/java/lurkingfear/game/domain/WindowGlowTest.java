package lurkingfear.game.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

import java.util.Optional;
import org.junit.jupiter.api.Test;

class WindowGlowTest {

  private static final Heading NORTH = new Heading(new Angle(0));
  private static final Heading EAST = new Heading(new Angle(90));
  private static final Fixture NORTH_WINDOW = Fixture.window(new Tile(0, 0), WallFace.Side.NORTH);
  private static final Fixture EAST_WINDOW = Fixture.window(new Tile(0, 0), WallFace.Side.EAST);

  @Test
  void a_window_one_meter_ahead_lies_in_the_middle_and_a_quarter_wide() {
    WindowGlow glow = glowOf(NORTH_WINDOW, new Position(0.5, 0.0), NORTH).orElseThrow();

    assertThat((glow.leftShare() + glow.rightShare()) / 2).isCloseTo(0.5, within(1e-9));
    assertThat(widthOf(glow)).isCloseTo(0.24, within(0.005));
  }

  @Test
  void a_window_four_meters_ahead_is_narrow() {
    WindowGlow glow = glowOf(NORTH_WINDOW, new Position(0.5, -3.0), NORTH).orElseThrow();

    assertThat(widthOf(glow)).isCloseTo(0.06, within(0.005));
  }

  @Test
  void a_window_seen_at_a_slant_is_narrower_than_seen_head_on() {
    Position slanted = new Position(0.5 - 2, 1.0 - 2);
    Position headOn = new Position(0.5, 1.0 - Math.hypot(2, 2));

    double slantedWidth = widthOf(glowOf(NORTH_WINDOW, slanted, NORTH).orElseThrow());
    double headOnWidth = widthOf(glowOf(NORTH_WINDOW, headOn, NORTH).orElseThrow());

    assertThat(slantedWidth).isLessThan(headOnWidth);
  }

  @Test
  void the_floor_before_the_window_glows_up_to_three_meters_away() {
    assertThat(glowOf(NORTH_WINDOW, new Position(0.5, -0.5), NORTH).orElseThrow().floorOpacity())
        .isCloseTo(0.075, within(1e-9));
    assertThat(glowOf(NORTH_WINDOW, new Position(0.5, -2.0), NORTH).orElseThrow().floorOpacity())
        .isEqualTo(0.0);
    assertThat(glowOf(NORTH_WINDOW, new Position(0.5, -5.0), NORTH).orElseThrow().floorOpacity())
        .isEqualTo(0.0);
  }

  @Test
  void a_window_behind_does_not_glow() {
    assertThat(glowOf(NORTH_WINDOW, new Position(0.5, 2.0), NORTH)).isEmpty();
  }

  @Test
  void an_edge_slightly_behind_is_held_on_the_screen_edge() {
    Position beside = new Position(0.0, 0.1 + 1 / Math.tan(Math.toRadians(80)));

    WindowGlow glow = glowOf(EAST_WINDOW, beside, NORTH).orElseThrow();

    assertThat(glow.rightShare()).isEqualTo(1.0);
    assertThat(glow.leftShare()).isBetween(0.5, 1.0);
  }

  @Test
  void a_window_reaching_round_behind_the_shoulder_runs_to_its_own_screen_edge() {
    WindowGlow glow = glowOf(NORTH_WINDOW, new Position(0.5, 0.95), EAST).orElseThrow();

    assertThat(glow.leftShare()).isEqualTo(0.0);
    assertThat(glow.rightShare()).isCloseTo(0.46, within(0.01));
  }

  private static double widthOf(WindowGlow glow) {
    return glow.rightShare() - glow.leftShare();
  }

  private static Optional<WindowGlow> glowOf(Fixture window, Position listener, Heading heading) {
    return WindowGlow.of(window, listener, heading);
  }
}
