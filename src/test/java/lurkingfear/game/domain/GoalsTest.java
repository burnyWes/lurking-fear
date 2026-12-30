package lurkingfear.game.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Optional;
import org.junit.jupiter.api.Test;

class GoalsTest {

  private static final Tile SAFE = new Tile(0, 2);
  private static final Tile EXIT = new Tile(4, 2);

  @Test
  void a_chain_of_only_the_exit_leads_to_the_exit_at_once() {
    Goals goals = new Goals(Optional.empty(), Optional.of(EXIT));

    assertThat(goals.current()).contains(EXIT);
    assertThat(goals.isSafeAt(SAFE)).isFalse();
    assertThat(goals.isOpenExitAt(EXIT)).isTrue();
  }

  @Test
  void the_safe_comes_first_and_keeps_the_exit_shut() {
    Goals goals = new Goals(Optional.of(SAFE), Optional.of(EXIT));

    assertThat(goals.current()).contains(SAFE);
    assertThat(goals.isSafeAt(SAFE)).isTrue();
    assertThat(goals.isOpenExitAt(EXIT)).isFalse();
  }

  @Test
  void once_the_safe_is_open_the_exit_follows() {
    Goals goals = new Goals(Optional.of(SAFE), Optional.of(EXIT));

    goals.safeOpened();

    assertThat(goals.current()).contains(EXIT);
    assertThat(goals.isSafeAt(SAFE)).isFalse();
    assertThat(goals.isOpenExitAt(EXIT)).isTrue();
  }

  @Test
  void without_any_goal_nothing_leads_anywhere() {
    Goals goals = new Goals(Optional.empty(), Optional.empty());

    assertThat(goals.current()).isEmpty();
    assertThat(goals.isOpenExitAt(EXIT)).isFalse();
  }
}
