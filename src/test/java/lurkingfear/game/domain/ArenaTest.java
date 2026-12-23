package lurkingfear.game.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.within;

import org.junit.jupiter.api.Test;

class ArenaTest {

  private final Arena tutorial = Arena.tutorial();

  @Test
  void tutorial_arena_has_three_by_three_tiles() {
    assertThat(tutorial.contains(new Tile(0, 0))).isTrue();
    assertThat(tutorial.contains(new Tile(2, 2))).isTrue();
    assertThat(tutorial.contains(new Tile(3, 1))).isFalse();
    assertThat(tutorial.contains(new Tile(1, 3))).isFalse();
  }

  @Test
  void bottom_and_top_middle_tiles_lie_in_the_middle_column() {
    assertThat(tutorial.bottomMiddle()).isEqualTo(new Tile(1, 0));
    assertThat(tutorial.topMiddle()).isEqualTo(new Tile(1, 2));
  }

  @Test
  void tile_centers_are_one_meter_apart() {
    assertThat(tutorial.centerOf(new Tile(0, 0))).isEqualTo(new Position(0.5, 0.5));
    assertThat(tutorial.centerOf(new Tile(1, 2))).isEqualTo(new Position(1.5, 2.5));
  }

  @Test
  void spans_the_diagonal_of_the_arena() {
    assertThat(tutorial.span().meters()).isCloseTo(Math.sqrt(18), within(1e-9));
  }

  @Test
  void rejects_tiles_outside_the_arena() {
    assertThatThrownBy(() -> tutorial.centerOf(new Tile(3, 0)))
        .isInstanceOf(IllegalArgumentException.class);
  }

  @Test
  void needs_at_least_one_tile() {
    assertThatThrownBy(() -> new Arena(0, 3)).isInstanceOf(IllegalArgumentException.class);
  }
}
