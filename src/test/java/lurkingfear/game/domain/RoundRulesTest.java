package lurkingfear.game.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.Optional;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;

class RoundRulesTest {

  private static final Milliseconds SECOND = new Milliseconds(1000);

  @Test
  void the_tutorial_is_cleared_with_the_fifth_kill() {
    assertThat(RoundRules.tutorial().isClearedAfter(4)).isFalse();
    assertThat(RoundRules.tutorial().isClearedAfter(5)).isTrue();
  }

  @Test
  void the_arcade_round_is_never_cleared() {
    assertThat(RoundRules.arcade().isClearedAfter(1000)).isFalse();
  }

  @Test
  void the_tutorial_brings_one_zombie_at_a_time_every_five_seconds() {
    RoundRules tutorial = RoundRules.tutorial();

    assertThat(tutorial.zombies()).isEqualTo(ZombieKind.tutorial());
    assertThat(tutorial.schedule())
        .isEqualTo(
            SpawnSchedule.only(
                EnemyKind.ZOMBIE, 1, new Milliseconds(5000), new Milliseconds(5000)));
    assertThat(tutorial.killsToClear()).contains(5);
  }

  @Test
  void the_tutorial_zombies_stand_farther_and_farther_ahead_of_the_player_in_the_middle_column() {
    RoundRules tutorial = RoundRules.tutorial();
    Position player = tutorial.player();

    assertThat(player).isEqualTo(new Position(1.5, 0.5));
    assertThat(IntStream.range(0, 5).mapToObj(spawned -> spotOf(tutorial, spawned)))
        .allSatisfy(spot -> assertThat(spot.rightMeters()).isEqualTo(player.rightMeters()))
        .extracting(spot -> player.distanceTo(spot).meters())
        .containsExactly(2.0, 5.0, 10.0, 15.0, 19.0);
  }

  private static Position spotOf(RoundRules rules, int spawnedSoFar) {
    return rules.enemySpawn().spotFor(spawnedSoFar, new FixedRandomness(0));
  }

  @Test
  void the_arcade_brings_zombies_and_dogs_from_the_edge_on_its_schedule() {
    RoundRules arcade = RoundRules.arcade();

    assertThat(arcade.player()).isEqualTo(new Position(10, 10));
    assertThat(arcade.enemySpawn())
        .isEqualTo(new SpawnPoint.RandomEdge(Arena.arcade(), new Position(10, 10)));
    assertThat(arcade.zombies()).isEqualTo(ZombieKind.arcade());
    assertThat(arcade.dogs()).isEqualTo(DogKind.arcade());
    assertThat(arcade.schedule()).isEqualTo(SpawnSchedule.arcade());
    assertThat(arcade.killsToClear()).isEmpty();
  }

  @Test
  void hands_out_the_blueprint_of_each_kind() {
    RoundRules arcade = RoundRules.arcade();

    assertThat(arcade.blueprintOf(EnemyKind.ZOMBIE)).isEqualTo(ZombieKind.arcade());
    assertThat(arcade.blueprintOf(EnemyKind.DOG)).isEqualTo(DogKind.arcade());
  }

  @Test
  void rejects_clearing_without_kills() {
    Arena arena = Arena.tutorial();
    assertThatThrownBy(() ->
            new RoundRules(
                arena,
                arena.middle(),
                new SpawnPoint.FixedSpot(new Position(1.5, 2.5)),
                ZombieKind.tutorial(),
                DogKind.arcade(),
                SpawnSchedule.only(EnemyKind.ZOMBIE, 1, SECOND, SECOND),
                Optional.of(0)))
        .isInstanceOf(IllegalArgumentException.class);
  }
}
