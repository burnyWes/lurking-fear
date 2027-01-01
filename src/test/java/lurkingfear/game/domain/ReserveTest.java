package lurkingfear.game.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.Optional;
import org.junit.jupiter.api.Test;

class ReserveTest {

  @Test
  void an_unlimited_reserve_always_gives_what_is_wanted() {
    Reserve unlimited = Reserve.unlimited();

    assertThat(unlimited.takeable(WeaponKind.PISTOL, 15)).isEqualTo(15);
    assertThat(unlimited.without(WeaponKind.SHOTGUN, 6).takeable(WeaponKind.SHOTGUN, 6))
        .isEqualTo(6);
    assertThat(unlimited.shownFor(WeaponKind.PISTOL)).isEmpty();
  }

  @Test
  void a_limited_reserve_gives_at_most_what_it_holds() {
    Reserve limited = Reserve.limited(30, 4);

    assertThat(limited.takeable(WeaponKind.PISTOL, 15)).isEqualTo(15);
    assertThat(limited.takeable(WeaponKind.SHOTGUN, 6)).isEqualTo(4);
    assertThat(limited.without(WeaponKind.PISTOL, 15).takeable(WeaponKind.PISTOL, 20))
        .isEqualTo(15);
  }

  @Test
  void a_limited_reserve_shows_its_count_per_weapon() {
    Reserve limited = Reserve.limited(30, 4);

    assertThat(limited.shownFor(WeaponKind.PISTOL)).isEqualTo(Optional.of(30));
    assertThat(limited.shownFor(WeaponKind.SHOTGUN)).isEqualTo(Optional.of(4));
  }

  @Test
  void rounds_added_raise_the_count() {
    assertThat(Reserve.limited(0, 0).with(WeaponKind.PISTOL, 30)).isEqualTo(Reserve.limited(30, 0));
    assertThat(Reserve.unlimited().with(WeaponKind.SHOTGUN, 6)).isEqualTo(Reserve.unlimited());
  }

  @Test
  void never_gives_more_than_it_holds() {
    assertThatThrownBy(() -> Reserve.limited(3, 0).without(WeaponKind.PISTOL, 4))
        .isInstanceOf(IllegalArgumentException.class);
    assertThatThrownBy(() -> Reserve.limited(-1, 0)).isInstanceOf(IllegalArgumentException.class);
  }
}
