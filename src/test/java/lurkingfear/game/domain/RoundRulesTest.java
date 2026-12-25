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

    assertThat(tutorial.mostEnemiesAtOnce()).isEqualTo(1);
    assertThat(tutorial.shortestSpawnPause()).isEqualTo(new Milliseconds(5000));
    assertThat(tutorial.longestSpawnPause()).isEqualTo(new Milliseconds(5000));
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
  void the_arcade_brings_one_dog_at_a_time_from_the_edge_every_three_seconds() {
    RoundRules arcade = RoundRules.arcade();

    assertThat(arcade.player()).isEqualTo(new Position(10, 10));
    assertThat(arcade.enemySpawn())
        .isEqualTo(new SpawnPoint.RandomEdge(Arena.arcade(), new Position(10, 10)));
    assertThat(arcade.enemies()).isEqualTo(DogKind.arcade());
    assertThat(arcade.mostEnemiesAtOnce()).isEqualTo(1);
    assertThat(arcade.shortestSpawnPause()).isEqualTo(new Milliseconds(3000));
    assertThat(arcade.longestSpawnPause()).isEqualTo(new Milliseconds(3000));
    assertThat(arcade.killsToClear()).isEmpty();
  }

  @Test
  void draws_the_spawn_pause_from_its_span() {
    RoundRules rules =
        rulesWith(8, new Milliseconds(3000), new Milliseconds(10_000), Optional.empty());

    assertThat(rules.spawnPauseFrom(new FixedRandomness(0))).isEqualTo(new Milliseconds(3000));
    assertThat(rules.spawnPauseFrom(new FixedRandomness(0.5))).isEqualTo(new Milliseconds(6500));
  }

  @Test
  void has_room_for_another_enemy_below_the_most_at_once() {
    RoundRules rules = rulesWith(8, SECOND, SECOND, Optional.empty());

    assertThat(rules.hasRoomBeside(7)).isTrue();
    assertThat(rules.hasRoomBeside(8)).isFalse();
  }

  @Test
  void rejects_a_spawn_pause_span_running_backwards() {
    assertThatThrownBy(() -> rulesWith(1, new Milliseconds(2000), SECOND, Optional.empty()))
        .isInstanceOf(IllegalArgumentException.class);
  }

  @Test
  void rejects_clearing_without_kills() {
    assertThatThrownBy(() -> rulesWith(1, SECOND, SECOND, Optional.of(0)))
        .isInstanceOf(IllegalArgumentException.class);
  }

  @Test
  void rejects_a_round_without_room_for_a_zombie() {
    assertThatThrownBy(() -> rulesWith(0, SECOND, SECOND, Optional.empty()))
        .isInstanceOf(IllegalArgumentException.class);
  }

  private static RoundRules rulesWith(
      int mostZombiesAtOnce,
      Milliseconds shortest,
      Milliseconds longest,
      Optional<Integer> killsToClear) {
    Arena arena = Arena.tutorial();
    return new RoundRules(
        arena,
        arena.middle(),
        new SpawnPoint.FixedSpot(new Position(1.5, 2.5)),
        ZombieKind.tutorial(),
        mostZombiesAtOnce,
        shortest,
        longest,
        killsToClear);
  }
}
