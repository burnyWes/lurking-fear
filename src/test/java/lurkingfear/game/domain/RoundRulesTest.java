package lurkingfear.game.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;

class RoundRulesTest {

  private static final Milliseconds SECOND = new Milliseconds(1000);
  private static final ZombieKind RISING_ARCADE_ZOMBIES =
      ZombieKind.arcade().withRevival(ZombieRevival.inTheMaze());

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
                Optional.of(0),
                Optional.empty(),
                Optional.empty(),
                Optional.empty()))
        .isInstanceOf(IllegalArgumentException.class);
  }

  @Test
  void the_story_starts_in_the_middle_of_the_bottom_room_and_walks_one_meter_per_second() {
    RoundRules story = RoundRules.story(StoryLevel.ONE);

    assertThat(story.arena()).isEqualTo(Arena.storyLevelOne());
    assertThat(story.player()).isEqualTo(new Position(1.5, 0.5));
    assertThat(story.walkingPace()).contains(new Speed(1));
    assertThat(story.exit()).contains(new Tile(9, 9));
  }

  @Test
  void the_story_brings_a_single_arcade_zombie_on_its_tile() {
    RoundRules story = RoundRules.story(StoryLevel.ONE);

    assertThat(story.zombies()).isEqualTo(RISING_ARCADE_ZOMBIES);
    assertThat(story.enemySpawn())
        .isEqualTo(new SpawnPoint.InSequence(List.of(new Position(8.5, 9.5))));
    assertThat(story.schedule())
        .isEqualTo(
            SpawnSchedule.only(EnemyKind.ZOMBIE, 1, new Milliseconds(0), new Milliseconds(0)));
    assertThat(story.mostEnemiesInAll()).contains(1);
    assertThat(story.allowsAnotherEnemyAfter(0)).isTrue();
    assertThat(story.allowsAnotherEnemyAfter(1)).isFalse();
    assertThat(story.killsToClear()).isEmpty();
  }

  @Test
  void level_two_brings_three_arcade_zombies_on_their_tiles_in_reading_order() {
    RoundRules level = RoundRules.story(StoryLevel.TWO);
    Arena arena = Arena.storyLevelTwo();

    assertThat(level.arena()).isEqualTo(arena);
    assertThat(level.player()).isEqualTo(arena.centerOf(arena.tileMarked(TileMark.PLAYER)));
    assertThat(level.exit()).contains(arena.tileMarked(TileMark.EXIT));
    assertThat(level.walkingPace()).contains(new Speed(1));
    assertThat(level.zombies()).isEqualTo(RISING_ARCADE_ZOMBIES);
    assertThat(level.enemySpawn())
        .isEqualTo(
            new SpawnPoint.InSequence(
                arena.tilesMarked(TileMark.ZOMBIE).stream().map(arena::centerOf).toList()));
    assertThat(level.schedule())
        .isEqualTo(
            SpawnSchedule.only(EnemyKind.ZOMBIE, 3, new Milliseconds(0), new Milliseconds(0)));
    assertThat(level.mostEnemiesInAll()).contains(3);
    assertThat(level.killsToClear()).isEmpty();
  }

  @Test
  void level_two_places_its_zombies_on_their_tiles_in_reading_order() {
    Arena arena = Arena.storyLevelTwo();

    assertThat(RoundRules.story(StoryLevel.TWO).placements())
        .isEqualTo(
            arena.tilesMarked(TileMark.ZOMBIE).stream()
                .map(tile -> new EnemyPlacement(EnemyKind.ZOMBIE, arena.centerOf(tile)))
                .toList());
  }

  @Test
  void a_random_level_places_its_zombies_and_then_its_dogs() {
    Arena corridor = Arena.drawn(List.of("00000000"));
    GeneratedLevel level =
        new GeneratedLevel(
            corridor,
            new Tile(0, 0),
            new Tile(7, 0),
            List.of(new Tile(6, 0)),
            List.of(new Tile(4, 0), new Tile(5, 0)),
            List.of());

    RoundRules rules = RoundRules.random(level);

    assertThat(rules.placements())
        .containsExactly(
            new EnemyPlacement(EnemyKind.ZOMBIE, new Position(6.5, 0.5)),
            new EnemyPlacement(EnemyKind.DOG, new Position(4.5, 0.5)),
            new EnemyPlacement(EnemyKind.DOG, new Position(5.5, 0.5)));
    assertThat(rules.mostEnemiesInAll()).contains(3);
  }

  @Test
  void tutorial_and_arcade_place_nobody_and_spawn_by_their_schedule() {
    assertThat(RoundRules.tutorial().placements()).isEmpty();
    assertThat(RoundRules.arcade().placements()).isEmpty();
  }

  @Test
  void tutorial_and_arcade_neither_walk_nor_have_an_exit_nor_limit_their_enemies() {
    for (RoundRules rules : List.of(RoundRules.tutorial(), RoundRules.arcade())) {
      assertThat(rules.zombies().revival()).isEmpty();
      assertThat(rules.walkingPace()).isEmpty();
      assertThat(rules.exit()).isEmpty();
      assertThat(rules.allowsAnotherEnemyAfter(1000)).isTrue();
    }
  }
}
