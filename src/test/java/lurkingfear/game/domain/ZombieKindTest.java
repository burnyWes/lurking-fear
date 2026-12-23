package lurkingfear.game.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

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
    assertThatThrownBy(() -> new ZombieKind(new Speed(0), 0, 3))
        .isInstanceOf(IllegalArgumentException.class);
  }

  @Test
  void rejects_a_span_running_backwards() {
    assertThatThrownBy(() -> new ZombieKind(new Speed(0), 5, 4))
        .isInstanceOf(IllegalArgumentException.class);
  }
}
