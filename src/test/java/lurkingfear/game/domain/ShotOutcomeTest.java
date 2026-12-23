package lurkingfear.game.domain;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class ShotOutcomeTest {

  @Test
  void only_a_miss_is_no_hit() {
    assertThat(ShotOutcome.MISS.isHit()).isFalse();
    assertThat(ShotOutcome.HIT.isHit()).isTrue();
    assertThat(ShotOutcome.CRITICAL.isHit()).isTrue();
  }
}
