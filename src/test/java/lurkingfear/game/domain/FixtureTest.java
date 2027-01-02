package lurkingfear.game.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

import org.junit.jupiter.api.Test;

class FixtureTest {

  private static final Tile TOP_LEFT = new Tile(0, 9);

  @Test
  void a_window_lies_in_the_middle_of_the_wall_edge_on_its_side_of_the_tile() {
    assertThat(Fixture.window(TOP_LEFT, WallFace.Side.NORTH).spot())
        .isEqualTo(new Position(0.5, 10.0));
    assertThat(Fixture.window(new Tile(0, 8), WallFace.Side.WEST).spot())
        .isEqualTo(new Position(0.0, 8.5));
    assertThat(Fixture.window(new Tile(1, 1), WallFace.Side.EAST).spot())
        .isEqualTo(new Position(2.0, 1.5));
    assertThat(Fixture.window(new Tile(1, 1), WallFace.Side.SOUTH).spot())
        .isEqualTo(new Position(1.5, 1.0));
  }

  @Test
  void a_window_reaches_forty_centimeters_to_both_sides_along_its_wall_edge() {
    assertThat(Fixture.window(new Tile(1, 1), WallFace.Side.NORTH).windowEdges())
        .containsExactly(new Position(1.1, 2.0), new Position(1.9, 2.0));
    assertThat(Fixture.window(new Tile(1, 1), WallFace.Side.EAST).windowEdges())
        .containsExactly(new Position(2.0, 1.1), new Position(2.0, 1.9));
  }

  @Test
  void a_neon_tube_and_a_drip_lie_in_the_middle_of_their_tile() {
    assertThat(Fixture.neonTube(new Tile(1, 9)).spot()).isEqualTo(new Position(1.5, 9.5));
    assertThat(Fixture.drip(TOP_LEFT).spot()).isEqualTo(new Position(0.5, 9.5));
  }

  @Test
  void only_the_neon_tube_hangs_from_the_ceiling() {
    assertThat(Fixture.neonTube(TOP_LEFT).kind().hangsFromCeiling()).isTrue();
    assertThat(Fixture.window(TOP_LEFT, WallFace.Side.NORTH).kind().hangsFromCeiling()).isFalse();
    assertThat(Fixture.drip(TOP_LEFT).kind().hangsFromCeiling()).isFalse();
  }

  @Test
  void a_fixture_sounds_full_at_its_spot_half_at_four_meters_and_silent_from_eight() {
    Fixture drip = Fixture.drip(TOP_LEFT);

    assertThat(drip.loudnessFor(new Position(0.5, 9.5))).isEqualTo(Loudness.FULL);
    assertThat(drip.loudnessFor(new Position(0.5, 5.5)).fraction()).isCloseTo(0.5, within(1e-9));
    assertThat(drip.loudnessFor(new Position(0.5, 1.5))).isEqualTo(Loudness.SILENT);
    assertThat(drip.loudnessFor(new Position(0.5, 0.5))).isEqualTo(Loudness.SILENT);
  }

  @Test
  void a_fixture_heard_up_to_twelve_meters_sounds_half_at_six_and_silent_from_twelve() {
    Fixture window = Fixture.window(new Tile(0, 0), WallFace.Side.SOUTH);
    Distance twelveMeters = new Distance(12);

    assertThat(window.loudnessFor(new Position(0.5, 6), twelveMeters).fraction())
        .isCloseTo(0.5, within(1e-9));
    assertThat(window.loudnessFor(new Position(0.5, 12), twelveMeters)).isEqualTo(Loudness.SILENT);
    assertThat(window.loudnessFor(new Position(0.5, 6), new Distance(8)))
        .isEqualTo(window.loudnessFor(new Position(0.5, 6)));
  }

  @Test
  void the_ceiling_height_does_not_count_towards_the_distance() {
    Fixture tube = Fixture.neonTube(new Tile(0, 5));

    assertThat(tube.loudnessFor(new Position(0.5, 5.5))).isEqualTo(Loudness.FULL);
    assertThat(tube.loudnessFor(new Position(0.5, 1.5)).fraction()).isCloseTo(0.5, within(1e-9));
  }

  @Test
  void windows_and_neon_tubes_loop_while_the_drip_does_not() {
    assertThat(FixtureKind.WINDOW.loop()).contains(Sound.RAIN_ON_WINDOW);
    assertThat(FixtureKind.NEON_TUBE.loop()).contains(Sound.NEON_HUM);
    assertThat(FixtureKind.DRIP.loop()).isEmpty();
  }
}
