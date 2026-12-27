package lurkingfear.game.domain;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class WeaponStatusTest {

  @Test
  void an_empty_magazine_is_empty() {
    assertThat(new WeaponStatus(WeaponKind.PISTOL, 0, false).isEmpty()).isTrue();
  }

  @Test
  void a_single_round_is_not_empty() {
    assertThat(new WeaponStatus(WeaponKind.SHOTGUN, 1, true).isEmpty()).isFalse();
  }
}
