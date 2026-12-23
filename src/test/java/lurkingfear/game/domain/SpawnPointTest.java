package lurkingfear.game.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

import org.junit.jupiter.api.Test;

class SpawnPointTest {

  private static final Position ARCADE_PLAYER = new Position(10, 10);

  @Test
  void a_fixed_spot_is_always_the_same() {
    SpawnPoint fixed = new SpawnPoint.FixedSpot(new Position(1.5, 2.5));

    assertThat(fixed.spotFor(new FixedRandomness(0))).isEqualTo(new Position(1.5, 2.5));
    assertThat(fixed.spotFor(new FixedRandomness(0.7))).isEqualTo(new Position(1.5, 2.5));
  }

  @Test
  void a_random_edge_turns_the_whole_way_round_the_player() {
    assertRandomEdgeSpot(0, new Position(10, 19.5));
    assertRandomEdgeSpot(0.25, new Position(19.5, 10));
    assertRandomEdgeSpot(0.5, new Position(10, 0.5));
    assertRandomEdgeSpot(0.75, new Position(0.5, 10));
  }

  private static void assertRandomEdgeSpot(double fraction, Position expected) {
    SpawnPoint edge = new SpawnPoint.RandomEdge(Arena.arcade(), ARCADE_PLAYER);

    Position spot = edge.spotFor(new FixedRandomness(fraction));

    assertThat(spot.rightMeters()).isCloseTo(expected.rightMeters(), within(1e-9));
    assertThat(spot.aheadMeters()).isCloseTo(expected.aheadMeters(), within(1e-9));
  }
}
