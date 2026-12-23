package lurkingfear.game.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.Optional;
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
  void the_arcade_player_stands_in_the_middle_facing_the_spawn() {
    RoundRules arcade = RoundRules.arcade();

    assertThat(arcade.player()).isEqualTo(new Position(10, 10));
    assertThat(arcade.zombieSpawn()).isEqualTo(new Position(10, 19.5));
  }

  @Test
  void rejects_a_respawn_span_running_backwards() {
    assertThatThrownBy(() -> rulesWith(new Milliseconds(2000), SECOND, Optional.empty()))
        .isInstanceOf(IllegalArgumentException.class);
  }

  @Test
  void rejects_clearing_without_kills() {
    assertThatThrownBy(() -> rulesWith(SECOND, SECOND, Optional.of(0)))
        .isInstanceOf(IllegalArgumentException.class);
  }

  private static RoundRules rulesWith(
      Milliseconds shortest, Milliseconds longest, Optional<Integer> killsToClear) {
    Arena arena = Arena.tutorial();
    return new RoundRules(
        arena,
        arena.middle(),
        arena.frontEdgeStraightAheadOf(arena.middle()),
        ZombieKind.tutorial(),
        shortest,
        longest,
        killsToClear);
  }
}
