package lurkingfear.game.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

class LoadoutTest {

  @Test
  void a_fresh_loadout_draws_the_pistol_with_both_magazines_full_and_three_bites_left() {
    assertThat(Loadout.fresh())
        .isEqualTo(new Loadout(WeaponKind.PISTOL, 15, 6, new PlayerHealth(3)));
  }

  @Test
  void rejects_negative_rounds() {
    assertThatThrownBy(() -> new Loadout(WeaponKind.PISTOL, -1, 6, PlayerHealth.full()))
        .isInstanceOf(IllegalArgumentException.class);
    assertThatThrownBy(() -> new Loadout(WeaponKind.PISTOL, 15, -1, PlayerHealth.full()))
        .isInstanceOf(IllegalArgumentException.class);
  }

  @Test
  void rejects_more_rounds_than_a_magazine_holds() {
    assertThatThrownBy(() -> new Loadout(WeaponKind.PISTOL, 16, 6, PlayerHealth.full()))
        .isInstanceOf(IllegalArgumentException.class);
    assertThatThrownBy(() -> new Loadout(WeaponKind.PISTOL, 15, 7, PlayerHealth.full()))
        .isInstanceOf(IllegalArgumentException.class);
  }

  @Test
  void accepts_empty_magazines() {
    assertThat(new Loadout(WeaponKind.SHOTGUN, 0, 0, new PlayerHealth(1)).shotgunRounds()).isZero();
  }

  @Test
  void rejects_a_dead_player() {
    assertThatThrownBy(() -> new Loadout(WeaponKind.PISTOL, 15, 6, new PlayerHealth(0)))
        .isInstanceOf(IllegalArgumentException.class);
  }

  @Test
  void a_fresh_loadout_carries_both_weapons_an_unlimited_reserve_and_no_medikit() {
    Loadout fresh = Loadout.fresh();

    assertThat(fresh.reserve()).isEqualTo(Reserve.unlimited());
    assertThat(fresh.carriesShotgun()).isTrue();
    assertThat(fresh.medikits()).isZero();
  }

  @Test
  void a_new_story_starts_with_a_full_pistol_and_nothing_else() {
    assertThat(Loadout.storyStart())
        .isEqualTo(
            new Loadout(
                WeaponKind.PISTOL, 15, 0, PlayerHealth.full(), Reserve.limited(0, 0), false, 0));
  }

  @Test
  void the_shotgun_is_drawn_only_when_carried() {
    assertThatThrownBy(() ->
            new Loadout(
                WeaponKind.SHOTGUN, 15, 6, PlayerHealth.full(), Reserve.limited(0, 0), false, 0))
        .isInstanceOf(IllegalArgumentException.class);
  }

  @Test
  void rejects_negative_medikits() {
    assertThatThrownBy(() ->
            new Loadout(
                WeaponKind.PISTOL, 15, 6, PlayerHealth.full(), Reserve.unlimited(), true, -1))
        .isInstanceOf(IllegalArgumentException.class);
  }
}
