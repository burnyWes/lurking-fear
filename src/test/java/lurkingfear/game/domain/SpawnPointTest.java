package lurkingfear.game.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.within;

import java.util.List;
import org.junit.jupiter.api.Test;

class SpawnPointTest {

  private static final Position ARCADE_PLAYER = new Position(10, 10);
  private static final Position NEAR = new Position(1.5, 2.5);
  private static final Position MIDDLE = new Position(1.5, 5.5);
  private static final Position FAR = new Position(1.5, 10.5);

  @Test
  void a_fixed_spot_is_always_the_same() {
    SpawnPoint fixed = new SpawnPoint.FixedSpot(new Position(1.5, 2.5));

    assertThat(fixed.spotFor(0, new FixedRandomness(0))).isEqualTo(new Position(1.5, 2.5));
    assertThat(fixed.spotFor(3, new FixedRandomness(0.7))).isEqualTo(new Position(1.5, 2.5));
  }

  @Test
  void a_random_edge_turns_the_whole_way_round_the_player() {
    assertRandomEdgeSpot(0, new Position(10, 19.5));
    assertRandomEdgeSpot(0.25, new Position(19.5, 10));
    assertRandomEdgeSpot(0.5, new Position(10, 0.5));
    assertRandomEdgeSpot(0.75, new Position(0.5, 10));
  }

  @Test
  void a_sequence_hands_out_its_spots_in_the_order_of_spawning() {
    SpawnPoint sequence = new SpawnPoint.InSequence(List.of(NEAR, MIDDLE, FAR));

    assertThat(sequence.spotFor(0, new FixedRandomness(0))).isEqualTo(NEAR);
    assertThat(sequence.spotFor(1, new FixedRandomness(0))).isEqualTo(MIDDLE);
    assertThat(sequence.spotFor(2, new FixedRandomness(0))).isEqualTo(FAR);
  }

  @Test
  void a_sequence_keeps_its_last_spot_once_used_up() {
    SpawnPoint sequence = new SpawnPoint.InSequence(List.of(NEAR, MIDDLE, FAR));

    assertThat(sequence.spotFor(3, new FixedRandomness(0))).isEqualTo(FAR);
    assertThat(sequence.spotFor(10, new FixedRandomness(0))).isEqualTo(FAR);
  }

  @Test
  void a_sequence_needs_at_least_one_spot() {
    assertThatThrownBy(() -> new SpawnPoint.InSequence(List.of()))
        .isInstanceOf(IllegalArgumentException.class);
  }

  private static void assertRandomEdgeSpot(double fraction, Position expected) {
    SpawnPoint edge = new SpawnPoint.RandomEdge(Arena.arcade(), ARCADE_PLAYER);

    Position spot = edge.spotFor(0, new FixedRandomness(fraction));

    assertThat(spot.rightMeters()).isCloseTo(expected.rightMeters(), within(1e-9));
    assertThat(spot.aheadMeters()).isCloseTo(expected.aheadMeters(), within(1e-9));
  }
}
