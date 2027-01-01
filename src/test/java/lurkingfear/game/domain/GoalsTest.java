package lurkingfear.game.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

class GoalsTest {

  private static final Tile SAFE = new Tile(0, 2);
  private static final Tile EXIT = new Tile(4, 2);
  private static final Tile SILENT_TILE = new Tile(1, 0);
  private static final Tile PINGING_TILE = new Tile(3, 0);
  private static final Goal.Field SILENT_FIELD =
      new Goal.Field(FieldNumber.of(1), Set.of(SILENT_TILE), false);
  private static final Goal.Field PINGING_FIELD =
      new Goal.Field(FieldNumber.of(3), Set.of(PINGING_TILE, new Tile(4, 0)), true);

  @Test
  void a_chain_of_only_the_exit_leads_to_the_exit_at_once() {
    Goals goals = new Goals(List.of(new Goal.Exit(EXIT)));

    assertThat(goals.current()).contains(new Goal.Exit(EXIT));
    assertThat(goals.pinging()).contains(new Goal.Exit(EXIT));
    assertThat(goals.isSafeAt(SAFE)).isFalse();
    assertThat(goals.isOpenExitAt(EXIT)).isTrue();
  }

  @Test
  void the_safe_comes_first_and_keeps_the_exit_shut() {
    Goals goals = new Goals(List.of(new Goal.Safe(SAFE), new Goal.Exit(EXIT)));

    assertThat(goals.pinging()).contains(new Goal.Safe(SAFE));
    assertThat(goals.isSafeAt(SAFE)).isTrue();
    assertThat(goals.isOpenExitAt(EXIT)).isFalse();
  }

  @Test
  void once_the_safe_is_open_the_exit_follows() {
    Goals goals = new Goals(List.of(new Goal.Safe(SAFE), new Goal.Exit(EXIT)));

    goals.safeOpened();

    assertThat(goals.current()).contains(new Goal.Exit(EXIT));
    assertThat(goals.isSafeAt(SAFE)).isFalse();
    assertThat(goals.isOpenExitAt(EXIT)).isTrue();
  }

  @Test
  void without_any_goal_nothing_leads_anywhere() {
    Goals goals = new Goals(List.of());

    assertThat(goals.current()).isEmpty();
    assertThat(goals.pinging()).isEmpty();
    assertThat(goals.isOpenExitAt(EXIT)).isFalse();
    assertThat(goals.reachFieldAt(SILENT_TILE)).isEmpty();
  }

  @Test
  void a_silent_field_is_the_current_goal_but_does_not_ping() {
    Goals goals = new Goals(List.of(SILENT_FIELD, new Goal.Exit(EXIT)));

    assertThat(goals.current()).contains(SILENT_FIELD);
    assertThat(goals.pinging()).isEmpty();
  }

  @Test
  void a_pinging_field_pings_while_it_is_the_current_goal() {
    Goals goals = new Goals(List.of(PINGING_FIELD, new Goal.Exit(EXIT)));

    assertThat(goals.pinging()).contains(PINGING_FIELD);
  }

  @Test
  void only_the_current_field_can_be_reached_and_only_once() {
    Goals goals = new Goals(List.of(SILENT_FIELD, PINGING_FIELD, new Goal.Exit(EXIT)));

    assertThat(goals.reachFieldAt(PINGING_TILE)).isEmpty();
    assertThat(goals.reachFieldAt(SILENT_TILE)).contains(FieldNumber.of(1));
    assertThat(goals.reachFieldAt(SILENT_TILE)).isEmpty();
    assertThat(goals.pinging()).contains(PINGING_FIELD);
    assertThat(goals.reachFieldAt(new Tile(4, 0))).contains(FieldNumber.of(3));
    assertThat(goals.current()).contains(new Goal.Exit(EXIT));
  }

  @Test
  void the_exit_opens_only_once_it_is_the_current_goal() {
    Goals goals = new Goals(List.of(SILENT_FIELD, new Goal.Exit(EXIT)));

    assertThat(goals.isOpenExitAt(EXIT)).isFalse();
    goals.reachFieldAt(SILENT_TILE);
    assertThat(goals.isOpenExitAt(EXIT)).isTrue();
  }

  @Test
  void the_safe_is_passed_only_once_it_is_open() {
    Goals goals = new Goals(List.of(new Goal.Safe(SAFE), new Goal.Exit(EXIT)));

    assertThat(goals.hasPassed(ChainLink.SAFE)).isFalse();
    goals.safeOpened();
    assertThat(goals.hasPassed(ChainLink.SAFE)).isTrue();
    assertThat(goals.hasPassed(ChainLink.EXIT)).isFalse();
  }

  @Test
  void a_field_is_passed_only_once_it_is_reached() {
    Goals goals = new Goals(List.of(SILENT_FIELD, PINGING_FIELD, new Goal.Exit(EXIT)));

    assertThat(goals.hasPassed(ChainLink.field(1))).isFalse();
    goals.reachFieldAt(SILENT_TILE);
    assertThat(goals.hasPassed(ChainLink.field(1))).isTrue();
    assertThat(goals.hasPassed(ChainLink.field(3))).isFalse();
    goals.reachFieldAt(PINGING_TILE);
    assertThat(goals.hasPassed(ChainLink.field(3))).isTrue();
  }

  @Test
  void a_link_outside_the_chain_is_never_passed() {
    Goals goals = new Goals(List.of(SILENT_FIELD, new Goal.Exit(EXIT)));

    goals.reachFieldAt(SILENT_TILE);

    assertThat(goals.hasPassed(ChainLink.SAFE)).isFalse();
    assertThat(goals.hasPassed(ChainLink.field(2))).isFalse();
  }
}
