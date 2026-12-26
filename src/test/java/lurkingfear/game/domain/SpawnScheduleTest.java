package lurkingfear.game.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.EnumSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.Test;

class SpawnScheduleTest {

  private static final Milliseconds SECOND = new Milliseconds(1000);
  private static final Milliseconds MINUTE = new Milliseconds(60_000);
  private static final Milliseconds EARLY = new Milliseconds(0);
  private static final Kills ONE_KILL = Kills.none().plus(EnemyKind.ZOMBIE);
  private static final Set<EnemyKind> NOBODY = EnumSet.noneOf(EnemyKind.class);
  private static final Set<EnemyKind> ZOMBIES_ONLY = EnumSet.of(EnemyKind.ZOMBIE);
  private static final Set<EnemyKind> DOGS_ONLY = EnumSet.of(EnemyKind.DOG);
  private static final Set<EnemyKind> BOTH = EnumSet.allOf(EnemyKind.class);

  @Test
  void the_arcade_opening_holds_a_single_zombie_until_the_first_kill() {
    assertThat(welcomeAt(new Headcount(1, 0), minutes(1), Kills.none())).isEqualTo(NOBODY);
    assertThat(SpawnSchedule.arcade().hasRoomBeside(new Headcount(1, 0), minutes(1), Kills.none()))
        .isFalse();
    assertThat(welcomeAt(new Headcount(0, 0), EARLY, Kills.none())).isEqualTo(ZOMBIES_ONLY);
  }

  @Test
  void the_first_kill_ends_the_arcade_opening() {
    assertThat(welcomeAt(new Headcount(1, 0), minutes(1), ONE_KILL)).isEqualTo(ZOMBIES_ONLY);
  }

  @Test
  void the_arcade_opening_ends_after_two_minutes_at_the_latest() {
    assertThat(SpawnSchedule.arcade().hasRoomBeside(new Headcount(1, 0), minutes(2), Kills.none()))
        .isTrue();
  }

  @Test
  void up_to_two_minutes_two_zombies_and_no_dog_share_the_arcade() {
    Milliseconds justBefore = minutes(2).minus(new Milliseconds(1));

    assertThat(welcomeAt(new Headcount(1, 0), justBefore, ONE_KILL)).isEqualTo(ZOMBIES_ONLY);
    assertThat(welcomeAt(new Headcount(2, 0), justBefore, ONE_KILL)).isEqualTo(NOBODY);
  }

  @Test
  void the_next_stage_holds_from_its_first_moment() {
    assertThat(welcomeAt(new Headcount(2, 0), minutes(2), ONE_KILL)).isEqualTo(BOTH);
  }

  @Test
  void up_to_three_minutes_three_places_hold_one_dog() {
    Milliseconds playTime = seconds(150);

    assertThat(welcomeAt(new Headcount(2, 0), playTime, ONE_KILL)).isEqualTo(BOTH);
    assertThat(welcomeAt(new Headcount(3, 0), playTime, ONE_KILL)).isEqualTo(NOBODY);
    assertThat(welcomeAt(new Headcount(2, 1), playTime, ONE_KILL)).isEqualTo(NOBODY);
  }

  @Test
  void up_to_four_minutes_four_places_hold_one_dog() {
    Milliseconds playTime = seconds(210);

    assertThat(welcomeAt(new Headcount(3, 1), playTime, ONE_KILL)).isEqualTo(NOBODY);
    assertThat(welcomeAt(new Headcount(2, 1), playTime, ONE_KILL)).isEqualTo(ZOMBIES_ONLY);
    assertThat(welcomeAt(new Headcount(3, 0), playTime, ONE_KILL)).isEqualTo(BOTH);
  }

  @Test
  void up_to_six_minutes_four_places_hold_two_dogs() {
    Milliseconds playTime = minutes(5);

    assertThat(welcomeAt(new Headcount(2, 1), playTime, ONE_KILL)).isEqualTo(BOTH);
    assertThat(welcomeAt(new Headcount(2, 2), playTime, ONE_KILL)).isEqualTo(NOBODY);
    assertThat(welcomeAt(new Headcount(3, 1), playTime, ONE_KILL)).isEqualTo(NOBODY);
  }

  @Test
  void up_to_eight_minutes_six_places_hold_two_dogs() {
    Milliseconds playTime = minutes(7);

    assertThat(welcomeAt(new Headcount(4, 2), playTime, ONE_KILL)).isEqualTo(NOBODY);
    assertThat(welcomeAt(new Headcount(3, 2), playTime, ONE_KILL)).isEqualTo(NOBODY);
    assertThat(SpawnSchedule.arcade().hasRoomBeside(new Headcount(3, 2), playTime, ONE_KILL))
        .isFalse();
  }

  @Test
  void after_eight_minutes_six_places_hold_three_dogs() {
    Milliseconds playTime = minutes(9);

    assertThat(welcomeAt(new Headcount(3, 2), playTime, ONE_KILL)).isEqualTo(DOGS_ONLY);
    assertThat(welcomeAt(new Headcount(4, 2), playTime, ONE_KILL)).isEqualTo(NOBODY);
    assertThat(welcomeAt(new Headcount(3, 3), playTime, ONE_KILL)).isEqualTo(NOBODY);
    assertThat(welcomeAt(new Headcount(5, 0), playTime, ONE_KILL)).isEqualTo(BOTH);
  }

  @Test
  void two_dogs_hold_back_new_zombies_in_any_stage() {
    SpawnSchedule schedule = mixed(new SpawnStage(Optional.empty(), 6, 6), 0.25);

    assertThat(
            schedule.nextKind(new Headcount(0, 1), EARLY, Kills.none(), new FixedRandomness(0.5)))
        .contains(EnemyKind.ZOMBIE);
    assertThat(schedule.nextKind(new Headcount(0, 2), EARLY, Kills.none(), refusingChance()))
        .contains(EnemyKind.DOG);
  }

  @Test
  void the_arcade_brings_a_dog_with_a_quarter_chance() {
    SpawnSchedule arcade = SpawnSchedule.arcade();
    Headcount inPlay = new Headcount(2, 0);

    assertThat(arcade.nextKind(inPlay, minutes(2), ONE_KILL, new FixedRandomness(0.24)))
        .contains(EnemyKind.DOG);
    assertThat(arcade.nextKind(inPlay, minutes(2), ONE_KILL, new FixedRandomness(0.25)))
        .contains(EnemyKind.ZOMBIE);
  }

  @Test
  void the_arcade_pauses_five_to_twenty_seconds() {
    assertThat(SpawnSchedule.arcade().pauseFrom(new FixedRandomness(0))).isEqualTo(seconds(5));
    assertThat(SpawnSchedule.arcade().pauseFrom(new FixedRandomness(0.5)))
        .isEqualTo(new Milliseconds(12_500));
    assertThat(SpawnSchedule.arcade().pauseFrom(new FixedRandomness(1))).isEqualTo(seconds(20));
  }

  @Test
  void zombies_only_join_while_places_are_free() {
    SpawnSchedule schedule = SpawnSchedule.only(EnemyKind.ZOMBIE, 3, SECOND, SECOND);

    assertThat(schedule.hasRoomBeside(new Headcount(2, 0), EARLY, Kills.none())).isTrue();
    assertThat(schedule.hasRoomBeside(new Headcount(3, 0), EARLY, Kills.none())).isFalse();
  }

  @Test
  void a_zombie_only_schedule_brings_zombies_without_rolling() {
    SpawnSchedule schedule = SpawnSchedule.only(EnemyKind.ZOMBIE, 3, SECOND, SECOND);

    assertThat(schedule.nextKind(new Headcount(0, 0), EARLY, Kills.none(), refusingChance()))
        .contains(EnemyKind.ZOMBIE);
  }

  @Test
  void a_dog_only_schedule_brings_dogs_without_rolling() {
    SpawnSchedule schedule = SpawnSchedule.only(EnemyKind.DOG, 1, SECOND, SECOND);

    assertThat(schedule.nextKind(new Headcount(0, 0), EARLY, Kills.none(), refusingChance()))
        .contains(EnemyKind.DOG);
    assertThat(schedule.hasRoomBeside(new Headcount(0, 1), EARLY, Kills.none())).isFalse();
  }

  @Test
  void a_full_field_brings_nobody() {
    SpawnSchedule schedule = SpawnSchedule.only(EnemyKind.ZOMBIE, 1, SECOND, SECOND);

    assertThat(schedule.nextKind(new Headcount(1, 0), EARLY, Kills.none(), refusingChance()))
        .isEmpty();
  }

  @Test
  void rolls_a_dog_below_its_share_and_a_zombie_from_it_on() {
    SpawnSchedule schedule = mixed(new SpawnStage(Optional.empty(), 4, 2), 0.25);

    assertThat(
            schedule.nextKind(new Headcount(0, 0), EARLY, Kills.none(), new FixedRandomness(0.24)))
        .contains(EnemyKind.DOG);
    assertThat(
            schedule.nextKind(new Headcount(0, 0), EARLY, Kills.none(), new FixedRandomness(0.25)))
        .contains(EnemyKind.ZOMBIE);
  }

  @Test
  void brings_a_zombie_once_the_dogs_are_at_their_most() {
    SpawnSchedule schedule = mixed(new SpawnStage(Optional.empty(), 4, 1), 0.25);

    assertThat(schedule.nextKind(new Headcount(0, 1), EARLY, Kills.none(), refusingChance()))
        .contains(EnemyKind.ZOMBIE);
  }

  @Test
  void draws_the_pause_from_its_span() {
    SpawnSchedule schedule =
        SpawnSchedule.only(EnemyKind.ZOMBIE, 8, new Milliseconds(3000), new Milliseconds(10_000));

    assertThat(schedule.pauseFrom(new FixedRandomness(0))).isEqualTo(new Milliseconds(3000));
    assertThat(schedule.pauseFrom(new FixedRandomness(0.5))).isEqualTo(new Milliseconds(6500));
  }

  @Test
  void the_stage_in_force_is_the_first_whose_end_is_still_ahead() {
    SpawnSchedule schedule =
        new SpawnSchedule(
            Optional.empty(),
            List.of(
                new SpawnStage(Optional.of(MINUTE), 1, 0), new SpawnStage(Optional.empty(), 2, 0)),
            SECOND,
            SECOND,
            0);
    Headcount oneZombie = new Headcount(1, 0);

    assertThat(schedule.hasRoomBeside(oneZombie, new Milliseconds(59_999), Kills.none())).isFalse();
    assertThat(schedule.hasRoomBeside(oneZombie, MINUTE, Kills.none())).isTrue();
  }

  @Test
  void rejects_a_schedule_without_stages() {
    assertThatThrownBy(() -> new SpawnSchedule(Optional.empty(), List.of(), SECOND, SECOND, 0))
        .isInstanceOf(IllegalArgumentException.class);
  }

  @Test
  void rejects_an_open_ended_stage_before_the_last() {
    assertThatThrownBy(() ->
            new SpawnSchedule(
                Optional.empty(),
                List.of(
                    new SpawnStage(Optional.empty(), 1, 0), new SpawnStage(Optional.empty(), 2, 0)),
                SECOND,
                SECOND,
                0))
        .isInstanceOf(IllegalArgumentException.class);
  }

  @Test
  void rejects_a_last_stage_with_an_end() {
    assertThatThrownBy(() ->
            new SpawnSchedule(
                Optional.empty(),
                List.of(new SpawnStage(Optional.of(MINUTE), 1, 0)),
                SECOND,
                SECOND,
                0))
        .isInstanceOf(IllegalArgumentException.class);
  }

  @Test
  void rejects_stage_ends_out_of_order() {
    assertThatThrownBy(() ->
            new SpawnSchedule(
                Optional.empty(),
                List.of(
                    new SpawnStage(Optional.of(MINUTE), 1, 0),
                    new SpawnStage(Optional.of(MINUTE), 2, 0),
                    new SpawnStage(Optional.empty(), 3, 0)),
                SECOND,
                SECOND,
                0))
        .isInstanceOf(IllegalArgumentException.class);
  }

  @Test
  void rejects_a_pause_span_running_backwards() {
    assertThatThrownBy(() -> SpawnSchedule.only(EnemyKind.ZOMBIE, 1, MINUTE, SECOND))
        .isInstanceOf(IllegalArgumentException.class);
  }

  @Test
  void rejects_a_dog_share_outside_zero_to_one() {
    assertThatThrownBy(() -> mixed(new SpawnStage(Optional.empty(), 1, 1), -0.1))
        .isInstanceOf(IllegalArgumentException.class);
    assertThatThrownBy(() -> mixed(new SpawnStage(Optional.empty(), 1, 1), 1.1))
        .isInstanceOf(IllegalArgumentException.class);
  }

  private static Set<EnemyKind> welcomeAt(Headcount inPlay, Milliseconds playTime, Kills kills) {
    SpawnSchedule arcade = SpawnSchedule.arcade();
    Set<EnemyKind> welcome = EnumSet.noneOf(EnemyKind.class);
    arcade.nextKind(inPlay, playTime, kills, new FixedRandomness(0)).ifPresent(welcome::add);
    arcade.nextKind(inPlay, playTime, kills, new FixedRandomness(0.99)).ifPresent(welcome::add);
    return welcome;
  }

  private static Milliseconds minutes(long count) {
    return new Milliseconds(count * MINUTE.value());
  }

  private static Milliseconds seconds(long count) {
    return new Milliseconds(count * SECOND.value());
  }

  private static SpawnSchedule mixed(SpawnStage stage, double dogShare) {
    return new SpawnSchedule(Optional.empty(), List.of(stage), SECOND, SECOND, dogShare);
  }

  private static Randomness refusingChance() {
    return () -> {
      throw new AssertionError("no roll expected");
    };
  }
}
