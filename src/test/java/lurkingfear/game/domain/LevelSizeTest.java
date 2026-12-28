package lurkingfear.game.domain;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class LevelSizeTest {

  @Test
  void each_size_has_its_side_length_rooms_and_most_zombies() {
    assertThat(LevelSize.SMALL.sideLength()).isEqualTo(11);
    assertThat(LevelSize.SMALL.rooms()).isEqualTo(2);
    assertThat(LevelSize.SMALL.mostZombies()).isEqualTo(5);
    assertThat(LevelSize.MEDIUM.sideLength()).isEqualTo(17);
    assertThat(LevelSize.MEDIUM.rooms()).isEqualTo(4);
    assertThat(LevelSize.MEDIUM.mostZombies()).isEqualTo(10);
    assertThat(LevelSize.LARGE.sideLength()).isEqualTo(25);
    assertThat(LevelSize.LARGE.rooms()).isEqualTo(7);
    assertThat(LevelSize.LARGE.mostZombies()).isEqualTo(15);
  }

  @Test
  void rolled_zombies_start_at_a_third_of_the_most_rounded_up() {
    assertThat(LevelSize.SMALL.fewestRolledZombies()).isEqualTo(2);
    assertThat(LevelSize.MEDIUM.fewestRolledZombies()).isEqualTo(4);
    assertThat(LevelSize.LARGE.fewestRolledZombies()).isEqualTo(5);
  }

  @Test
  void grows_and_shrinks_one_step_and_stays_at_the_ends() {
    assertThat(LevelSize.SMALL.larger()).isEqualTo(LevelSize.MEDIUM);
    assertThat(LevelSize.MEDIUM.larger()).isEqualTo(LevelSize.LARGE);
    assertThat(LevelSize.LARGE.larger()).isEqualTo(LevelSize.LARGE);
    assertThat(LevelSize.LARGE.smaller()).isEqualTo(LevelSize.MEDIUM);
    assertThat(LevelSize.MEDIUM.smaller()).isEqualTo(LevelSize.SMALL);
    assertThat(LevelSize.SMALL.smaller()).isEqualTo(LevelSize.SMALL);
  }
}
