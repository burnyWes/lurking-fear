package lurkingfear.game.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

import java.util.List;
import org.junit.jupiter.api.Test;

class TileBoundsTest {

  private final TileBounds bounds = new TileBounds(2, 1, 4, 3);

  @Test
  void a_point_inside_stays_where_it_is() {
    assertThat(bounds.clamp(new Position(3.2, 2.7))).isEqualTo(new Position(3.2, 2.7));
  }

  @Test
  void a_point_outside_is_moved_onto_the_edge_with_right_and_top_one_tile_further() {
    assertThat(bounds.clamp(new Position(0, 9))).isEqualTo(new Position(2, 4));
    assertThat(bounds.clamp(new Position(9, -3))).isEqualTo(new Position(5, 1));
  }

  @Test
  void the_bounds_enclose_the_given_tiles() {
    assertThat(TileBounds.around(List.of(new Tile(3, 5), new Tile(1, 2), new Tile(2, 7))))
        .isEqualTo(new TileBounds(1, 2, 3, 7));
  }

  @Test
  void bounds_need_a_tile() {
    assertThatIllegalArgumentException().isThrownBy(() -> TileBounds.around(List.of()));
    assertThatIllegalArgumentException().isThrownBy(() -> new TileBounds(3, 0, 2, 0));
  }
}
