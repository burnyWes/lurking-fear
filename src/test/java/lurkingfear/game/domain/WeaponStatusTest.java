package lurkingfear.game.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Optional;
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

  @Test
  void is_exhausted_only_with_an_empty_magazine_and_an_empty_reserve() {
    assertThat(new WeaponStatus(WeaponKind.PISTOL, 0, false, Optional.of(0)).isExhausted())
        .isTrue();
    assertThat(new WeaponStatus(WeaponKind.PISTOL, 0, false, Optional.of(1)).isExhausted())
        .isFalse();
    assertThat(new WeaponStatus(WeaponKind.PISTOL, 1, false, Optional.of(0)).isExhausted())
        .isFalse();
    assertThat(new WeaponStatus(WeaponKind.PISTOL, 0, false).isExhausted()).isFalse();
  }
}
