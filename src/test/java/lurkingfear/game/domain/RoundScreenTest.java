package lurkingfear.game.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.Optional;
import org.junit.jupiter.api.Test;

class RoundScreenTest {

  @Test
  void requires_a_player_status() {
    assertThatThrownBy(() -> new RoundScreen(null)).isInstanceOf(NullPointerException.class);
  }

  @Test
  void shows_medikits_only_where_they_are_counted() {
    WeaponStatus pistol = new WeaponStatus(WeaponKind.PISTOL, 15, false);

    assertThat(new PlayerStatus(pistol, PlayerHealth.full()).medikits()).isEmpty();
    assertThat(new PlayerStatus(pistol, PlayerHealth.full(), 0).medikits()).contains(0);
  }

  @Test
  void rejects_less_than_no_medikit() {
    WeaponStatus pistol = new WeaponStatus(WeaponKind.PISTOL, 15, false);

    assertThatThrownBy(() -> new PlayerStatus(pistol, PlayerHealth.full(), Optional.of(-1)))
        .isInstanceOf(IllegalArgumentException.class);
  }
}
