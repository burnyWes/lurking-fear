package lurkingfear.game.infrastructure.settings;

import static org.assertj.core.api.Assertions.assertThat;

import lurkingfear.game.domain.LevelSize;
import lurkingfear.game.domain.RandomSetup;
import lurkingfear.game.domain.ZombieCount;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class RandomSetupFormatTest {

  @Test
  void writes_the_defaults_as_readable_text() {
    assertThat(RandomSetupFormat.write(RandomSetup.defaults())).isEqualTo("size=medium;zombies=3");
  }

  @Test
  void writes_rolled_zombies_as_random() {
    assertThat(RandomSetupFormat.write(new RandomSetup(LevelSize.LARGE, new ZombieCount.Rolled())))
        .isEqualTo("size=large;zombies=random");
  }

  @ParameterizedTest
  @EnumSource(LevelSize.class)
  void reads_what_it_wrote_for_every_size(LevelSize size) {
    for (ZombieCount zombies :
        new ZombieCount[] {
          new ZombieCount.Exact(0),
          new ZombieCount.Exact(size.mostZombies()),
          new ZombieCount.Rolled()
        }) {
      RandomSetup written = new RandomSetup(size, zombies);

      assertThat(RandomSetupFormat.read(RandomSetupFormat.write(written))).contains(written);
    }
  }

  @Test
  void caps_a_number_too_high_for_the_size() {
    assertThat(RandomSetupFormat.read("size=small;zombies=9"))
        .contains(new RandomSetup(LevelSize.SMALL, new ZombieCount.Exact(5)));
  }

  @Test
  void rejects_broken_text() {
    assertThat(RandomSetupFormat.read("")).isEmpty();
    assertThat(RandomSetupFormat.read("size=huge;zombies=3")).isEmpty();
    assertThat(RandomSetupFormat.read("size=small;zombies=many")).isEmpty();
    assertThat(RandomSetupFormat.read("size=small;zombies=-1")).isEmpty();
    assertThat(RandomSetupFormat.read("size=small")).isEmpty();
  }
}
