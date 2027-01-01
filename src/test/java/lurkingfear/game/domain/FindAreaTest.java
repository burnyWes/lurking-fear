package lurkingfear.game.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

class FindAreaTest {

  @Test
  void a_spot_in_a_room_marks_the_whole_room_with_its_obstacles() {
    Arena room = Arena.drawn(List.of("s00", "0m0", "000", " 0 ", " 0 "));

    Set<Tile> area = FindArea.around(room, Set.of(new Tile(0, 4)));

    assertThat(area)
        .containsExactlyInAnyOrder(
            new Tile(0, 4),
            new Tile(1, 4),
            new Tile(2, 4),
            new Tile(0, 3),
            new Tile(1, 3),
            new Tile(2, 3),
            new Tile(0, 2),
            new Tile(1, 2),
            new Tile(2, 2));
  }

  @Test
  void a_spot_in_a_passage_marks_the_floor_up_to_two_steps_away() {
    Arena passage = Arena.drawn(List.of("s00000"));

    assertThat(FindArea.around(passage, Set.of(new Tile(0, 0))))
        .containsExactlyInAnyOrder(new Tile(0, 0), new Tile(1, 0), new Tile(2, 0));
  }

  @Test
  void the_steps_never_pass_through_a_wall() {
    Arena bend = Arena.drawn(List.of("0  ", "000", "s  "));

    assertThat(FindArea.around(bend, Set.of(new Tile(0, 0))))
        .containsExactlyInAnyOrder(new Tile(0, 0), new Tile(0, 1), new Tile(0, 2), new Tile(1, 1));
  }
}
