package lurkingfear.game.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

class PlayerHealthTest {

  @Test
  void a_fresh_player_is_alive() {
    assertThat(PlayerHealth.full().isDead()).isFalse();
  }

  @Test
  void survives_two_bites() {
    PlayerHealth bitten = PlayerHealth.full().afterBite();
    assertThat(bitten.isDead()).isFalse();

    assertThat(bitten.afterBite().isDead()).isFalse();
  }

  @Test
  void dies_from_the_third_bite() {
    assertThat(PlayerHealth.full().afterBite().afterBite().afterBite().isDead()).isTrue();
  }

  @Test
  void is_on_the_brink_once_the_next_bite_kills() {
    assertThat(PlayerHealth.full().isOnTheBrink()).isFalse();
    assertThat(PlayerHealth.full().afterBite().isOnTheBrink()).isFalse();
    assertThat(PlayerHealth.full().afterBite().afterBite().isOnTheBrink()).isTrue();
  }

  @Test
  void the_dead_cannot_be_bitten() {
    PlayerHealth dead = PlayerHealth.full().afterBite().afterBite().afterBite();

    assertThatThrownBy(dead::afterBite).isInstanceOf(IllegalStateException.class);
  }

  @Test
  void can_take_three_bites_at_most() {
    assertThat(PlayerHealth.full().afterBite().maximum()).isEqualTo(3);
  }

  @Test
  void a_medikit_heals_to_full_health() {
    PlayerHealth healed = new PlayerHealth(1).healed();

    assertThat(healed).isEqualTo(PlayerHealth.full());
    assertThat(healed.isFull()).isTrue();
    assertThat(new PlayerHealth(2).isFull()).isFalse();
  }

  @Test
  void the_dead_cannot_be_healed() {
    assertThatThrownBy(() -> new PlayerHealth(0).healed())
        .isInstanceOf(IllegalStateException.class);
  }

  @Test
  void rejects_negative_bites_left() {
    assertThatThrownBy(() -> new PlayerHealth(-1)).isInstanceOf(IllegalArgumentException.class);
  }
}
