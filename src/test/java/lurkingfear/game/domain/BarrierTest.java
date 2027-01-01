package lurkingfear.game.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Optional;
import org.junit.jupiter.api.Test;

class BarrierTest {

  @Test
  void s_is_drawn_as_a_small_and_m_as_a_medium_obstacle() {
    assertThat(Barrier.drawnAs('s')).contains(Barrier.SMALL);
    assertThat(Barrier.drawnAs('m')).contains(Barrier.MEDIUM);
  }

  @Test
  void other_symbols_are_no_obstacles() {
    assertThat(Barrier.drawnAs('0')).isEqualTo(Optional.empty());
    assertThat(Barrier.drawnAs(' ')).isEmpty();
    assertThat(Barrier.drawnAs('Z')).isEmpty();
  }

  @Test
  void walls_and_medium_obstacles_block_the_sight_but_small_ones_do_not() {
    assertThat(Barrier.WALL.blocksSight()).isTrue();
    assertThat(Barrier.MEDIUM.blocksSight()).isTrue();
    assertThat(Barrier.SMALL.blocksSight()).isFalse();
  }
}
