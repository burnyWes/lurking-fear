package lurkingfear.game.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.Optional;
import org.junit.jupiter.api.Test;

class ZombieKindTest {

  @Test
  void the_tutorial_zombie_stands_still_and_takes_exactly_three_hits() {
    ZombieKind tutorial = ZombieKind.tutorial();

    assertThat(tutorial.pace()).isEqualTo(new Speed(0));
    assertThat(tutorial.fewestHits()).isEqualTo(3);
    assertThat(tutorial.mostHits()).isEqualTo(3);
  }

  @Test
  void the_arcade_zombie_walks_half_a_meter_per_second_and_takes_four_to_eight_hits() {
    ZombieKind arcade = ZombieKind.arcade();

    assertThat(arcade.pace()).isEqualTo(new Speed(0.5));
    assertThat(arcade.fewestHits()).isEqualTo(4);
    assertThat(arcade.mostHits()).isEqualTo(8);
  }

  @Test
  void rolls_its_life_points_within_its_span() {
    assertThat(ZombieKind.arcade().lifePoints(new FixedRandomness(0))).isEqualTo(4);
    assertThat(ZombieKind.arcade().lifePoints(new FixedRandomness(0.5))).isEqualTo(6);
    assertThat(ZombieKind.arcade().lifePoints(new FixedRandomness(0.9999))).isEqualTo(8);
  }

  @Test
  void needs_at_least_one_hit() {
    assertThatThrownBy(() -> new ZombieKind(new Speed(0), 0, 3, Optional.empty()))
        .isInstanceOf(IllegalArgumentException.class);
  }

  @Test
  void rejects_a_span_running_backwards() {
    assertThatThrownBy(() -> new ZombieKind(new Speed(0), 5, 4, Optional.empty()))
        .isInstanceOf(IllegalArgumentException.class);
  }

  @Test
  void tutorial_and_arcade_zombies_never_rise_again() {
    assertThat(ZombieKind.tutorial().revival()).isEmpty();
    assertThat(ZombieKind.arcade().revival()).isEmpty();
  }

  @Test
  void a_kind_with_revival_keeps_everything_else() {
    ZombieKind rising = ZombieKind.arcade().withRevival(ZombieRevival.inTheMaze());

    assertThat(rising.revival()).contains(ZombieRevival.inTheMaze());
    assertThat(rising.pace()).isEqualTo(ZombieKind.arcade().pace());
    assertThat(rising.fewestHits()).isEqualTo(4);
    assertThat(rising.mostHits()).isEqualTo(8);
  }
}
