package lurkingfear.game.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;

class RoundRulesTest {

  private static final Milliseconds SECOND = new Milliseconds(1000);
  private static final ZombieKind RISING_ARCADE_ZOMBIES =
      ZombieKind.arcade().withRevival(ZombieRevival.inTheMaze());

  @Test
  void only_the_test_levels_leave_the_player_invulnerable() {
    assertThat(RoundRules.story(StoryLevel.DOG_TEST).invulnerable()).isTrue();
    assertThat(RoundRules.story(StoryLevel.SAFE_TEST).invulnerable()).isTrue();
    assertThat(RoundRules.story(StoryLevel.THREE).invulnerable()).isFalse();
    assertThat(RoundRules.tutorial().invulnerable()).isFalse();
    assertThat(RoundRules.arcade().invulnerable()).isFalse();
    assertThat(
            RoundRules.random(
                    new GeneratedLevel(
                        Arena.drawn(List.of("00")),
                        new Tile(0, 0),
                        new Tile(1, 0),
                        List.of(),
                        List.of()))
                .invulnerable())
        .isFalse();
  }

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
  void the_story_starts_in_the_middle_of_its_start_tile_and_walks_one_meter_per_second() {
    RoundRules story = RoundRules.story(StoryLevel.ONE);

    assertThat(story.arena()).isEqualTo(Arena.storyLevelOne());
    assertThat(story.player()).isEqualTo(new Position(7.5, 9.5));
    assertThat(story.walkingPace()).contains(new Speed(1));
    assertThat(story.exit()).contains(new Tile(0, 1));
  }

  @Test
  void the_story_brings_a_single_arcade_zombie_on_its_tile() {
    RoundRules story = RoundRules.story(StoryLevel.ONE);

    assertThat(story.zombies()).isEqualTo(RISING_ARCADE_ZOMBIES);
    assertThat(story.enemySpawn())
        .isEqualTo(new SpawnPoint.InSequence(List.of(new Position(0.5, 0.5))));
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

  @Test
  void the_story_levels_build_their_goal_chains() {
    Arena safeTest = Arena.storySafeTest();

    assertThat(RoundRules.story(StoryLevel.ONE).goals())
        .containsExactly(new Goal.Exit(new Tile(0, 1)));
    assertThat(RoundRules.story(StoryLevel.TWO).goals())
        .containsExactly(new Goal.Exit(Arena.storyLevelTwo().tileMarked(TileMark.EXIT)));
    assertThat(RoundRules.story(StoryLevel.SAFE_TEST).goals())
        .containsExactly(
            new Goal.Safe(safeTest.tileMarked(TileMark.SAFE)),
            new Goal.Exit(safeTest.tileMarked(TileMark.EXIT)));
  }

  @Test
  void the_field_test_chains_a_silent_field_a_pinging_field_and_the_exit() {
    RoundRules rules = RoundRules.story(StoryLevel.FIELD_TEST);

    assertThat(rules.goals())
        .containsExactly(
            new Goal.Field(FieldNumber.of(1), Set.of(new Tile(1, 0)), false),
            new Goal.Field(FieldNumber.of(3), Set.of(new Tile(3, 4), new Tile(4, 4)), true),
            new Goal.Exit(new Tile(0, 4)));
    assertThat(rules.hints())
        .containsExactly(new HintField(FieldNumber.of(2), Set.of(new Tile(2, 0))));
    assertThat(rules.placements()).isEmpty();
  }

  @Test
  void the_obstacle_test_chains_only_the_exit_and_places_two_zombies() {
    RoundRules rules = RoundRules.story(StoryLevel.OBSTACLE_TEST);

    assertThat(rules.goals()).containsExactly(new Goal.Exit(new Tile(0, 4)));
    assertThat(rules.hints()).isEmpty();
    assertThat(rules.player()).isEqualTo(new Position(3.5, 0.5));
    assertThat(rules.mostEnemiesInAll()).contains(2);
  }

  @Test
  void random_levels_chain_only_the_exit_and_tutorial_and_arcade_nothing() {
    GeneratedLevel level =
        new GeneratedLevel(
            Arena.drawn(List.of("0000")),
            new Tile(0, 0),
            new Tile(3, 0),
            List.of(),
            List.of(),
            List.of());

    assertThat(RoundRules.random(level).goals()).containsExactly(new Goal.Exit(new Tile(3, 0)));
    assertThat(RoundRules.tutorial().goals()).isEmpty();
    assertThat(RoundRules.arcade().goals()).isEmpty();
  }

  @Test
  void a_drawn_digit_needs_a_declared_field_and_a_declared_field_a_drawn_digit() {
    Arena arena = Arena.drawn(List.of("P10E"));

    assertThatThrownBy(() -> RoundRules.story(arena, List.of(), List.of(ChainLink.EXIT)))
        .isInstanceOf(IllegalArgumentException.class);
    assertThatThrownBy(() ->
            RoundRules.story(
                arena,
                List.of(EventField.of(1, FieldKind.SILENT), EventField.of(2, FieldKind.HINT)),
                List.of(ChainLink.field(1), ChainLink.EXIT)))
        .isInstanceOf(IllegalArgumentException.class);
  }

  @Test
  void a_hint_field_must_stay_out_of_the_chain_and_a_chain_field_must_be_in_it() {
    Arena arena = Arena.drawn(List.of("P10E"));

    assertThatThrownBy(() ->
            RoundRules.story(
                arena,
                List.of(EventField.of(1, FieldKind.HINT)),
                List.of(ChainLink.field(1), ChainLink.EXIT)))
        .isInstanceOf(IllegalArgumentException.class);
    assertThatThrownBy(() ->
            RoundRules.story(
                arena, List.of(EventField.of(1, FieldKind.SILENT)), List.of(ChainLink.EXIT)))
        .isInstanceOf(IllegalArgumentException.class);
    assertThatThrownBy(() ->
            RoundRules.story(
                arena, List.of(EventField.of(1, FieldKind.PINGING)), List.of(ChainLink.EXIT)))
        .isInstanceOf(IllegalArgumentException.class);
  }

  @Test
  void a_pinging_field_whose_center_lies_in_a_wall_is_rejected() {
    Arena arena = Arena.drawn(List.of("1 1", "P0E"));

    assertThatThrownBy(() ->
            RoundRules.story(
                arena,
                List.of(EventField.of(1, FieldKind.PINGING)),
                List.of(ChainLink.field(1), ChainLink.EXIT)))
        .isInstanceOf(IllegalArgumentException.class);
    assertThat(
            RoundRules.story(
                    arena,
                    List.of(EventField.of(1, FieldKind.SILENT)),
                    List.of(ChainLink.field(1), ChainLink.EXIT))
                .goals())
        .hasSize(2);
  }

  private static final Tile DOG_ENTRANCE = new Tile(2, 0);
  private static final Fixture ENTRANCE_WINDOW = Fixture.window(DOG_ENTRANCE, WallFace.Side.SOUTH);
  private static final List<ChainLink> SAFE_THEN_EXIT = List.of(ChainLink.SAFE, ChainLink.EXIT);

  @Test
  void a_trigger_field_sends_the_dog_through_the_window_of_its_entrance() {
    RoundRules rules =
        RoundRules.story(
            withEntranceWindow("T0000", "P3H0E"),
            List.of(EventField.trigger(3, ChainLink.SAFE)),
            SAFE_THEN_EXIT);

    assertThat(rules.trigger())
        .contains(
            new TriggerField(
                FieldNumber.of(3),
                Set.of(new Tile(1, 0)),
                Optional.of(ChainLink.SAFE),
                new Position(2.5, 0.5),
                ENTRANCE_WINDOW));
    assertThat(rules.goals()).hasSize(2);
  }

  @Test
  void a_trigger_field_without_a_link_is_armed_from_the_start() {
    RoundRules rules =
        RoundRules.story(
            withEntranceWindow("P3H0E"),
            List.of(EventField.of(3, FieldKind.TRIGGER)),
            List.of(ChainLink.EXIT));

    assertThat(rules.trigger())
        .hasValueSatisfying(trigger -> assertThat(trigger.armedAfter()).isEmpty());
  }

  @Test
  void a_trigger_field_and_a_dog_entrance_with_a_window_go_together() {
    assertThatThrownBy(() ->
            RoundRules.story(
                Arena.drawn(List.of("T0000", "P300E")),
                List.of(EventField.trigger(3, ChainLink.SAFE)),
                SAFE_THEN_EXIT))
        .isInstanceOf(IllegalArgumentException.class);
    assertThatThrownBy(
            () -> RoundRules.story(withEntranceWindow("T0000", "P0H0E"), List.of(), SAFE_THEN_EXIT))
        .isInstanceOf(IllegalArgumentException.class);
    assertThatThrownBy(() ->
            RoundRules.story(
                Arena.drawn(List.of("T0000", "P3H0E")),
                List.of(EventField.trigger(3, ChainLink.SAFE)),
                SAFE_THEN_EXIT))
        .isInstanceOf(IllegalArgumentException.class);
  }

  @Test
  void a_level_holds_at_most_one_trigger_field() {
    assertThatThrownBy(() ->
            RoundRules.story(
                withEntranceWindow("P3H4E"),
                List.of(EventField.of(3, FieldKind.TRIGGER), EventField.of(4, FieldKind.TRIGGER)),
                List.of(ChainLink.EXIT)))
        .isInstanceOf(IllegalArgumentException.class);
  }

  @Test
  void a_trigger_is_armed_only_by_a_link_of_the_chain_and_never_in_it() {
    assertThatThrownBy(() ->
            RoundRules.story(
                withEntranceWindow("P3H0E"),
                List.of(EventField.trigger(3, ChainLink.SAFE)),
                List.of(ChainLink.EXIT)))
        .isInstanceOf(IllegalArgumentException.class);
    assertThatThrownBy(() ->
            RoundRules.story(
                withEntranceWindow("P3H0E"),
                List.of(EventField.of(3, FieldKind.TRIGGER)),
                List.of(ChainLink.field(3), ChainLink.EXIT)))
        .isInstanceOf(IllegalArgumentException.class);
  }

  @Test
  void only_a_trigger_field_may_wait_for_a_link() {
    assertThatThrownBy(
            () -> new EventField(FieldNumber.of(3), FieldKind.SILENT, Optional.of(ChainLink.SAFE)))
        .isInstanceOf(IllegalArgumentException.class);
    assertThat(EventField.of(3, FieldKind.SILENT).armedAfter()).isEmpty();
  }

  @Test
  void the_story_levels_without_a_dog_entrance_have_no_trigger() {
    for (StoryLevel level : StoryLevel.values()) {
      if (level.arena().tilesMarked(TileMark.DOG_ENTRANCE).isEmpty()) {
        assertThat(RoundRules.story(level).trigger()).as(level.name()).isEmpty();
      }
    }
    assertThat(RoundRules.arcade().trigger()).isEmpty();
  }

  private static Arena withEntranceWindow(String... rowsFromTop) {
    return Arena.drawn(List.of(rowsFromTop)).withFixtures(List.of(ENTRANCE_WINDOW));
  }
}
