package lurkingfear.game.infrastructure.settings;

import static org.assertj.core.api.Assertions.assertThat;

import lurkingfear.game.domain.EnemyCount;
import lurkingfear.game.domain.EnemyKind;
import lurkingfear.game.domain.LevelSize;
import lurkingfear.game.domain.RandomSetup;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class RandomSetupFormatTest {

  @Test
  void writes_the_defaults_as_readable_text() {
    assertThat(RandomSetupFormat.write(RandomSetup.defaults()))
        .isEqualTo("size=medium;zombies=3;dogs=0");
  }

  @Test
  void writes_rolled_zombies_as_random() {
    assertThat(RandomSetupFormat.write(new RandomSetup(LevelSize.LARGE, new EnemyCount.Rolled())))
        .isEqualTo("size=large;zombies=random;dogs=0");
  }

  @ParameterizedTest
  @EnumSource(LevelSize.class)
  void reads_what_it_wrote_for_every_size(LevelSize size) {
    for (EnemyCount zombies :
        new EnemyCount[] {
          new EnemyCount.Exact(0),
          new EnemyCount.Exact(size.mostOf(EnemyKind.ZOMBIE)),
          new EnemyCount.Rolled()
        }) {
      RandomSetup written = new RandomSetup(size, zombies, zombies.cappedTo(EnemyKind.DOG, size));

      assertThat(RandomSetupFormat.read(RandomSetupFormat.write(written))).contains(written);
    }
  }

  @Test
  void writes_the_dogs_after_the_zombies() {
    RandomSetup withDogs =
        new RandomSetup(LevelSize.SMALL, new EnemyCount.Exact(1), new EnemyCount.Rolled());

    assertThat(RandomSetupFormat.write(withDogs)).isEqualTo("size=small;zombies=1;dogs=random");
  }

  @Test
  void reads_a_setup_saved_before_dogs_as_one_without_dogs() {
    assertThat(RandomSetupFormat.read("size=small;zombies=2"))
        .contains(
            new RandomSetup(LevelSize.SMALL, new EnemyCount.Exact(2), new EnemyCount.Exact(0)));
  }

  @Test
  void caps_dogs_too_many_for_the_size() {
    assertThat(RandomSetupFormat.read("size=small;zombies=2;dogs=4"))
        .contains(
            new RandomSetup(LevelSize.SMALL, new EnemyCount.Exact(2), new EnemyCount.Exact(2)));
  }

  @Test
  void caps_a_number_too_high_for_the_size() {
    assertThat(RandomSetupFormat.read("size=small;zombies=9"))
        .contains(new RandomSetup(LevelSize.SMALL, new EnemyCount.Exact(5)));
  }

  @Test
  void rejects_broken_text() {
    assertThat(RandomSetupFormat.read("")).isEmpty();
    assertThat(RandomSetupFormat.read("size=huge;zombies=3")).isEmpty();
    assertThat(RandomSetupFormat.read("size=small;zombies=many")).isEmpty();
    assertThat(RandomSetupFormat.read("size=small;zombies=-1")).isEmpty();
    assertThat(RandomSetupFormat.read("size=small")).isEmpty();
    assertThat(RandomSetupFormat.read("size=small;zombies=1;dogs=many")).isEmpty();
  }
}
