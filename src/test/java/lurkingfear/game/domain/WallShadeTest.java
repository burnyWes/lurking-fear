package lurkingfear.game.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

import java.util.Optional;
import org.junit.jupiter.api.Test;

class WallShadeTest {

  private static final Position ORIGIN = new Position(0, 0);
  private static final Heading NORTH = new Heading(new Angle(0));
  private static final Heading EAST = new Heading(new Angle(90));

  @Test
  void a_full_wall_straight_ahead_fills_the_screen_from_the_middle() {
    WallShade shade = shadeOf(wallAt(0), Loudness.FULL, NORTH).orElseThrow();

    assertThat(shade.centerShare()).isEqualTo(0.5);
    assertThat(shade.widthShare()).isEqualTo(1.0);
    assertThat(shade.opacity()).isEqualTo(1.0);
  }

  @Test
  void a_wall_to_the_left_lies_at_the_left_edge_and_to_the_right_at_the_right_edge() {
    assertThat(shadeOf(wallAt(-90), Loudness.FULL, NORTH).orElseThrow().centerShare())
        .isCloseTo(0.0, within(1e-9));
    assertThat(shadeOf(wallAt(90), Loudness.FULL, NORTH).orElseThrow().centerShare())
        .isCloseTo(1.0, within(1e-9));
  }

  @Test
  void a_wall_half_way_to_the_right_lies_half_way_to_the_right_edge() {
    assertThat(shadeOf(wallAt(45), Loudness.FULL, NORTH).orElseThrow().centerShare())
        .isCloseTo(0.75, within(1e-9));
  }

  @Test
  void a_quieter_wall_is_narrower_and_fainter() {
    WallShade shade = shadeOf(wallAt(0), new Loudness(0.3), NORTH).orElseThrow();

    assertThat(shade.widthShare()).isCloseTo(0.44, within(1e-9));
    assertThat(shade.opacity()).isCloseTo(0.3, within(1e-9));
  }

  @Test
  void a_wall_slightly_behind_stays_at_the_edge_and_fades() {
    WallShade shade = shadeOf(wallAt(100), Loudness.FULL, NORTH).orElseThrow();

    assertThat(shade.centerShare()).isEqualTo(1.0);
    assertThat(shade.opacity()).isCloseTo(0.5, within(1e-9));
  }

  @Test
  void a_wall_behind_casts_no_shade() {
    assertThat(shadeOf(wallAt(110), Loudness.FULL, NORTH)).isEmpty();
    assertThat(shadeOf(wallAt(180), Loudness.FULL, NORTH)).isEmpty();
  }

  @Test
  void a_silent_wall_casts_no_shade() {
    assertThat(shadeOf(wallAt(0), Loudness.SILENT, NORTH)).isEmpty();
  }

  @Test
  void facing_east_shows_a_wall_in_the_east_in_the_middle() {
    assertThat(shadeOf(wallAt(90), Loudness.FULL, EAST).orElseThrow().centerShare())
        .isCloseTo(0.5, within(1e-9));
  }

  @Test
  void a_wall_reaches_the_full_height_a_medium_obstacle_two_thirds_and_a_small_one_a_third() {
    assertThat(shadeOf(wallAt(0), Loudness.FULL, NORTH).orElseThrow().heightShare()).isEqualTo(1.0);
    assertThat(heightShareOf(Barrier.MEDIUM)).isCloseTo(2.0 / 3, within(1e-9));
    assertThat(heightShareOf(Barrier.SMALL)).isCloseTo(1.0 / 3, within(1e-9));
  }

  @Test
  void an_obstacle_keeps_the_place_width_and_opacity_of_a_wall() {
    WallShade wall = shadeOf(wallAt(45), new Loudness(0.3), NORTH).orElseThrow();
    WallShade crate =
        WallShade.of(new WallHum(wallAt(45), new Loudness(0.3), Barrier.SMALL), ORIGIN, NORTH)
            .orElseThrow();

    assertThat(crate.centerShare()).isEqualTo(wall.centerShare());
    assertThat(crate.widthShare()).isEqualTo(wall.widthShare());
    assertThat(crate.opacity()).isEqualTo(wall.opacity());
  }

  private static double heightShareOf(Barrier barrier) {
    return WallShade.of(new WallHum(wallAt(0), Loudness.FULL, barrier), ORIGIN, NORTH)
        .orElseThrow()
        .heightShare();
  }

  private static Position wallAt(double bearingDegrees) {
    return ORIGIN.ahead(new Angle(bearingDegrees), new Distance(0.5));
  }

  private static Optional<WallShade> shadeOf(Position wall, Loudness loudness, Heading heading) {
    return WallShade.of(new WallHum(wall, loudness, Barrier.WALL), ORIGIN, heading);
  }
}
