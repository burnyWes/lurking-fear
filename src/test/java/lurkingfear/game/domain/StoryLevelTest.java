package lurkingfear.game.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class StoryLevelTest {

  @Test
  void level_one_leads_to_level_two_level_two_to_level_three_and_level_three_nowhere() {
    assertThat(StoryLevel.ONE.next()).contains(StoryLevel.TWO);
    assertThat(StoryLevel.TWO.next()).contains(StoryLevel.THREE);
    assertThat(StoryLevel.THREE.next()).isEmpty();
  }

  @Test
  void each_level_knows_its_title_and_its_arena() {
    assertThat(StoryLevel.ONE.title()).isEqualTo("Level 1");
    assertThat(StoryLevel.TWO.title()).isEqualTo("Level 2");
    assertThat(StoryLevel.SAFE_TEST.title()).isEqualTo("Testlevel");
    assertThat(StoryLevel.SAFE_TEST.arena()).isEqualTo(Arena.storySafeTest());
    assertThat(StoryLevel.ONE.arena()).isEqualTo(Arena.storyLevelOne());
    assertThat(StoryLevel.TWO.arena()).isEqualTo(Arena.storyLevelTwo());
  }

  @Test
  void level_one_has_no_password_and_level_two_left_up_right_right() {
    assertThat(StoryLevel.ONE.password()).isEmpty();
    assertThat(StoryLevel.TWO.password())
        .contains(
            StoryPassword.of(
                PasswordStroke.LEFT,
                PasswordStroke.UP,
                PasswordStroke.RIGHT,
                PasswordStroke.RIGHT));
  }

  @Test
  void the_safe_test_lies_outside_the_sequence_of_levels() {
    assertThat(StoryLevel.SAFE_TEST.next()).isEmpty();
    assertThat(Arrays.stream(StoryLevel.values()).map(StoryLevel::next))
        .doesNotContain(Optional.of(StoryLevel.SAFE_TEST));
  }

  @Test
  void the_safe_test_opens_with_down_down_up_up() {
    assertThat(
            StoryLevel.unlockedBy(
                StoryPassword.of(
                    PasswordStroke.DOWN,
                    PasswordStroke.DOWN,
                    PasswordStroke.UP,
                    PasswordStroke.UP)))
        .contains(StoryLevel.SAFE_TEST);
  }

  @Test
  void every_level_after_the_first_has_its_own_password() {
    List<StoryLevel> later = Arrays.stream(StoryLevel.values()).skip(1).toList();

    assertThat(later).allSatisfy(level -> assertThat(level.password()).isPresent());
    assertThat(later.stream().map(StoryLevel::password).distinct()).hasSameSizeAs(later);
  }

  @Test
  void a_password_unlocks_its_level_and_an_unknown_one_nothing() {
    for (StoryLevel level : StoryLevel.values()) {
      level
          .password()
          .ifPresent(password -> assertThat(StoryLevel.unlockedBy(password)).contains(level));
    }
    assertThat(
            StoryLevel.unlockedBy(
                StoryPassword.of(
                    PasswordStroke.DOWN,
                    PasswordStroke.DOWN,
                    PasswordStroke.DOWN,
                    PasswordStroke.DOWN)))
        .isEqualTo(Optional.empty());
  }

  @Test
  void level_one_and_level_two_start_facing_south_and_the_safe_test_north() {
    assertThat(StoryLevel.ONE.startFacing()).isEqualTo(CompassDirection.SOUTH);
    assertThat(StoryLevel.TWO.startFacing()).isEqualTo(CompassDirection.SOUTH);
    assertThat(StoryLevel.SAFE_TEST.startFacing()).isEqualTo(CompassDirection.NORTH);
  }

  @Test
  void the_field_test_starts_facing_east_and_leads_nowhere() {
    assertThat(StoryLevel.FIELD_TEST.title()).isEqualTo("Testlevel");
    assertThat(StoryLevel.FIELD_TEST.arena()).isEqualTo(Arena.storyFieldTest());
    assertThat(StoryLevel.FIELD_TEST.startFacing()).isEqualTo(CompassDirection.EAST);
    assertThat(StoryLevel.FIELD_TEST.next()).isEmpty();
    assertThat(Arrays.stream(StoryLevel.values()).map(StoryLevel::next))
        .doesNotContain(Optional.of(StoryLevel.FIELD_TEST));
  }

  @Test
  void the_password_left_left_right_right_unlocks_the_field_test() {
    assertThat(
            StoryLevel.unlockedBy(
                StoryPassword.of(
                    PasswordStroke.LEFT,
                    PasswordStroke.LEFT,
                    PasswordStroke.RIGHT,
                    PasswordStroke.RIGHT)))
        .contains(StoryLevel.FIELD_TEST);
  }

  @Test
  void the_field_test_declares_its_fields_and_chain() {
    assertThat(StoryLevel.FIELD_TEST.fields())
        .containsExactly(
            EventField.of(1, FieldKind.SILENT),
            EventField.of(2, FieldKind.HINT),
            EventField.of(3, FieldKind.PINGING));
    assertThat(StoryLevel.FIELD_TEST.goalChain())
        .containsExactly(ChainLink.field(1), ChainLink.field(3), ChainLink.EXIT);
    assertThat(StoryLevel.ONE.goalChain()).containsExactly(ChainLink.EXIT);
    assertThat(StoryLevel.SAFE_TEST.goalChain()).containsExactly(ChainLink.SAFE, ChainLink.EXIT);
  }

  @Test
  void only_the_four_test_levels_are_tests() {
    assertThat(Arrays.stream(StoryLevel.values()).filter(StoryLevel::isTest))
        .containsExactly(
            StoryLevel.SAFE_TEST,
            StoryLevel.FIELD_TEST,
            StoryLevel.OBSTACLE_TEST,
            StoryLevel.DOG_TEST);
  }

  @Test
  void every_level_can_be_set_up() {
    assertThat(StoryLevel.values()).allSatisfy(level -> RoundRules.story(level));
  }

  @Test
  void the_obstacle_test_starts_facing_north_leads_nowhere_and_chains_only_the_exit() {
    assertThat(StoryLevel.OBSTACLE_TEST.title()).isEqualTo("Testlevel");
    assertThat(StoryLevel.OBSTACLE_TEST.arena()).isEqualTo(Arena.storyObstacleTest());
    assertThat(StoryLevel.OBSTACLE_TEST.startFacing()).isEqualTo(CompassDirection.NORTH);
    assertThat(StoryLevel.OBSTACLE_TEST.next()).isEmpty();
    assertThat(Arrays.stream(StoryLevel.values()).map(StoryLevel::next))
        .doesNotContain(Optional.of(StoryLevel.OBSTACLE_TEST));
    assertThat(StoryLevel.OBSTACLE_TEST.fields()).isEmpty();
    assertThat(StoryLevel.OBSTACLE_TEST.goalChain()).containsExactly(ChainLink.EXIT);
  }

  @Test
  void the_password_up_up_down_down_unlocks_the_obstacle_test() {
    assertThat(
            StoryLevel.unlockedBy(
                StoryPassword.of(
                    PasswordStroke.UP,
                    PasswordStroke.UP,
                    PasswordStroke.DOWN,
                    PasswordStroke.DOWN)))
        .contains(StoryLevel.OBSTACLE_TEST);
  }

  @Test
  void the_obstacle_test_holds_a_crate_and_a_shelf_with_a_zombie_behind_each() {
    Arena arena = Arena.storyObstacleTest();

    assertThat(arena.obstacles())
        .containsOnly(
            Map.entry(new Tile(2, 2), Barrier.SMALL), Map.entry(new Tile(4, 2), Barrier.MEDIUM));
    assertThat(arena.tilesMarked(TileMark.ZOMBIE)).containsExactly(new Tile(2, 3), new Tile(4, 3));
    assertThat(arena.tileMarked(TileMark.PLAYER)).isEqualTo(new Tile(3, 0));
    assertThat(arena.tileMarked(TileMark.EXIT)).isEqualTo(new Tile(0, 4));
  }

  @Test
  void level_two_holds_two_tables_and_filing_cabinets_in_the_shaft() {
    assertThat(Arena.storyLevelTwo().obstacles())
        .containsOnly(
            Map.entry(new Tile(0, 0), Barrier.SMALL),
            Map.entry(new Tile(1, 4), Barrier.SMALL),
            Map.entry(new Tile(9, 6), Barrier.MEDIUM),
            Map.entry(new Tile(10, 6), Barrier.MEDIUM),
            Map.entry(new Tile(9, 5), Barrier.MEDIUM),
            Map.entry(new Tile(10, 5), Barrier.MEDIUM));
  }

  @Test
  void level_three_holds_a_filing_cabinet_next_to_the_safe() {
    assertThat(Arena.storyLevelThree().obstacles()).containsEntry(new Tile(6, 7), Barrier.MEDIUM);
  }

  @Test
  void the_dog_test_starts_facing_north_leads_nowhere_and_waits_for_the_safe() {
    assertThat(StoryLevel.DOG_TEST.title()).isEqualTo("Testlevel");
    assertThat(StoryLevel.DOG_TEST.arena()).isEqualTo(Arena.storyDogTest());
    assertThat(StoryLevel.DOG_TEST.startFacing()).isEqualTo(CompassDirection.NORTH);
    assertThat(StoryLevel.DOG_TEST.next()).isEmpty();
    assertThat(Arrays.stream(StoryLevel.values()).map(StoryLevel::next))
        .doesNotContain(Optional.of(StoryLevel.DOG_TEST));
    assertThat(StoryLevel.DOG_TEST.fields()).containsExactly(EventField.trigger(3, ChainLink.SAFE));
    assertThat(StoryLevel.DOG_TEST.goalChain()).containsExactly(ChainLink.SAFE, ChainLink.EXIT);
  }

  @Test
  void the_password_right_right_left_left_unlocks_the_dog_test() {
    assertThat(
            StoryLevel.unlockedBy(
                StoryPassword.of(
                    PasswordStroke.RIGHT,
                    PasswordStroke.RIGHT,
                    PasswordStroke.LEFT,
                    PasswordStroke.LEFT)))
        .contains(StoryLevel.DOG_TEST);
  }

  @Test
  void level_three_starts_facing_south_and_leads_nowhere() {
    assertThat(StoryLevel.THREE.title()).isEqualTo("Level 3");
    assertThat(StoryLevel.THREE.arena()).isEqualTo(Arena.storyLevelThree());
    assertThat(StoryLevel.THREE.startFacing()).isEqualTo(CompassDirection.SOUTH);
    assertThat(StoryLevel.THREE.next()).isEmpty();
  }

  @Test
  void the_password_up_right_down_left_unlocks_level_three() {
    assertThat(
            StoryLevel.unlockedBy(
                StoryPassword.of(
                    PasswordStroke.UP,
                    PasswordStroke.RIGHT,
                    PasswordStroke.DOWN,
                    PasswordStroke.LEFT)))
        .contains(StoryLevel.THREE);
  }

  @Test
  void level_one_speaks_a_hint_at_the_door_and_leaves_the_lift_pinging_from_the_start() {
    assertThat(StoryLevel.ONE.fields()).containsExactly(EventField.of(1, FieldKind.HINT));
    assertThat(StoryLevel.ONE.goalChain()).containsExactly(ChainLink.EXIT);
    assertThat(Arena.storyLevelOne().fieldTiles(FieldNumber.of(1))).containsExactly(new Tile(8, 4));
  }

  @Test
  void level_three_declares_its_fields_and_chain() {
    assertThat(StoryLevel.THREE.fields())
        .containsExactly(
            EventField.of(1, FieldKind.SILENT),
            EventField.of(2, FieldKind.PINGING),
            EventField.trigger(3, ChainLink.SAFE));
    assertThat(StoryLevel.THREE.goalChain())
        .containsExactly(ChainLink.field(1), ChainLink.field(2), ChainLink.SAFE, ChainLink.EXIT);
  }

  @Test
  void level_three_has_twenty_five_windows_thirty_eight_neon_tubes_and_no_drip() {
    List<Fixture> fixtures = Arena.storyLevelThree().fixtures();

    assertThat(fixtures).filteredOn(fixture -> fixture.kind() == FixtureKind.WINDOW).hasSize(25);
    assertThat(fixtures).filteredOn(fixture -> fixture.kind() == FixtureKind.NEON_TUBE).hasSize(38);
    assertThat(fixtures).noneMatch(fixture -> fixture.kind() == FixtureKind.DRIP);
  }

  @Test
  void level_three_holds_sixteen_zombies() {
    assertThat(Arena.storyLevelThree().tilesMarked(TileMark.ZOMBIE)).hasSize(16);
  }

  @Test
  void level_three_breaks_the_dog_in_through_the_south_window_of_its_entrance() {
    Arena arena = Arena.storyLevelThree();

    assertThat(arena.tileMarked(TileMark.DOG_ENTRANCE)).isEqualTo(new Tile(13, 0));
    assertThat(arena.windowAt(new Tile(13, 0)))
        .contains(Fixture.window(new Tile(13, 0), WallFace.Side.SOUTH));
    assertThat(arena.fieldTiles(FieldNumber.of(3))).hasSize(10);
    assertThat(arena.tileMarked(TileMark.PLAYER)).isEqualTo(new Tile(20, 7));
    assertThat(arena.tileMarked(TileMark.SAFE)).isEqualTo(new Tile(5, 7));
    assertThat(arena.tileMarked(TileMark.EXIT)).isEqualTo(new Tile(0, 10));
  }

  @Test
  void the_dog_test_breaks_the_dog_in_through_the_south_window_of_its_entrance() {
    Arena arena = Arena.storyDogTest();

    assertThat(arena.tileMarked(TileMark.DOG_ENTRANCE)).isEqualTo(new Tile(2, 0));
    assertThat(arena.windowAt(new Tile(2, 0)))
        .contains(Fixture.window(new Tile(2, 0), WallFace.Side.SOUTH));
    assertThat(arena.tilesMarked(TileMark.ZOMBIE)).isEmpty();
    assertThat(arena.fieldTiles(FieldNumber.of(3))).hasSize(5);
  }

  @Test
  void a_new_game_starts_with_the_pistol_alone() {
    assertThat(StoryLevel.ONE.startLoadout()).isEqualTo(Loadout.storyStart());
  }

  @Test
  void a_loaded_game_starts_with_a_pistol_thirty_rounds_in_reserve_and_one_medikit() {
    Loadout loaded =
        new Loadout(
            WeaponKind.PISTOL, 15, 0, PlayerHealth.full(), Reserve.limited(30, 0), false, 1);

    assertThat(StoryLevel.TWO.startLoadout()).isEqualTo(loaded);
    assertThat(StoryLevel.THREE.startLoadout()).isEqualTo(loaded);
  }

  @Test
  void the_test_levels_start_with_everything() {
    assertThat(StoryLevel.OBSTACLE_TEST.startLoadout()).isEqualTo(Loadout.fresh());
  }
}
