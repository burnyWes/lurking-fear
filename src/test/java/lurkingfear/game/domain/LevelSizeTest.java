package lurkingfear.game.domain;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class LevelSizeTest {

  @Test
  void each_size_has_its_side_length_rooms_and_most_zombies() {
    assertThat(LevelSize.SMALL.sideLength()).isEqualTo(11);
    assertThat(LevelSize.SMALL.rooms()).isEqualTo(2);
    assertThat(LevelSize.SMALL.mostOf(EnemyKind.ZOMBIE)).isEqualTo(5);
    assertThat(LevelSize.MEDIUM.sideLength()).isEqualTo(17);
    assertThat(LevelSize.MEDIUM.rooms()).isEqualTo(4);
    assertThat(LevelSize.MEDIUM.mostOf(EnemyKind.ZOMBIE)).isEqualTo(10);
    assertThat(LevelSize.LARGE.sideLength()).isEqualTo(25);
    assertThat(LevelSize.LARGE.rooms()).isEqualTo(7);
    assertThat(LevelSize.LARGE.mostOf(EnemyKind.ZOMBIE)).isEqualTo(15);
  }

  @Test
  void rolled_zombies_start_at_a_third_of_the_most_rounded_up() {
    assertThat(LevelSize.SMALL.fewestRolledOf(EnemyKind.ZOMBIE)).isEqualTo(2);
    assertThat(LevelSize.MEDIUM.fewestRolledOf(EnemyKind.ZOMBIE)).isEqualTo(4);
    assertThat(LevelSize.LARGE.fewestRolledOf(EnemyKind.ZOMBIE)).isEqualTo(5);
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

  @Test
  void each_size_allows_its_own_number_of_zombies_and_dogs() {
    assertThat(LevelSize.SMALL.mostOf(EnemyKind.ZOMBIE)).isEqualTo(5);
    assertThat(LevelSize.MEDIUM.mostOf(EnemyKind.ZOMBIE)).isEqualTo(10);
    assertThat(LevelSize.LARGE.mostOf(EnemyKind.ZOMBIE)).isEqualTo(15);
    assertThat(LevelSize.SMALL.mostOf(EnemyKind.DOG)).isEqualTo(2);
    assertThat(LevelSize.MEDIUM.mostOf(EnemyKind.DOG)).isEqualTo(3);
    assertThat(LevelSize.LARGE.mostOf(EnemyKind.DOG)).isEqualTo(5);
  }

  @Test
  void rolled_dogs_start_at_a_third_of_the_most_rounded_up() {
    assertThat(LevelSize.SMALL.fewestRolledOf(EnemyKind.DOG)).isEqualTo(1);
    assertThat(LevelSize.MEDIUM.fewestRolledOf(EnemyKind.DOG)).isEqualTo(1);
    assertThat(LevelSize.LARGE.fewestRolledOf(EnemyKind.DOG)).isEqualTo(2);
    assertThat(LevelSize.LARGE.fewestRolledOf(EnemyKind.ZOMBIE)).isEqualTo(5);
  }
}
