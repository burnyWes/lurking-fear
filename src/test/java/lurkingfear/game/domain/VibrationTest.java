package lurkingfear.game.domain;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class VibrationTest {

  @Test
  void hits_bites_and_death_are_felt() {
    assertThat(Vibration.accompanying(Sound.BODY_IMPACT)).contains(Vibration.HIT);
    assertThat(Vibration.accompanying(Sound.HEADSHOT)).contains(Vibration.HEADSHOT);
    assertThat(Vibration.accompanying(Sound.PLAYER_HURT)).contains(Vibration.BITE);
    assertThat(Vibration.accompanying(Sound.PLAYER_DEATH)).contains(Vibration.DEATH);
  }

  @Test
  void the_menu_is_felt() {
    assertThat(Vibration.accompanying(Sound.MENU_SELECT)).contains(Vibration.MENU_SELECT);
    assertThat(Vibration.accompanying(Sound.MENU_UNSELECT)).contains(Vibration.MENU_UNSELECT);
    assertThat(Vibration.accompanying(Sound.MENU_OPEN)).contains(Vibration.MENU_TRANSITION);
    assertThat(Vibration.accompanying(Sound.MENU_CLOSE)).contains(Vibration.MENU_TRANSITION);
  }

  @Test
  void opening_and_closing_a_menu_buzzes_briefly() {
    assertThat(Vibration.MENU_TRANSITION.duration()).isEqualTo(new Milliseconds(30));
  }

  @Test
  void zooming_the_map_is_not_felt() {
    assertThat(Vibration.accompanying(Sound.MAP_ZOOM_IN)).isEmpty();
    assertThat(Vibration.accompanying(Sound.MAP_ZOOM_OUT)).isEmpty();
  }

  @Test
  void other_sounds_are_not_felt() {
    assertThat(Vibration.accompanying(Sound.PISTOL_SHOT)).isEmpty();
    assertThat(Vibration.accompanying(Sound.WALL_IMPACT)).isEmpty();
    assertThat(Vibration.accompanying(Sound.ZOMBIE_BITE)).isEmpty();
    assertThat(Vibration.accompanying(Sound.HEARTBEAT)).isEmpty();
  }

  @Test
  void a_headshot_buzzes_twice_briefly() {
    assertThat(Vibration.HEADSHOT.pattern())
        .containsExactly(new Milliseconds(40), new Milliseconds(60), new Milliseconds(40));
    assertThat(Vibration.HEADSHOT.duration()).isEqualTo(new Milliseconds(140));
  }

  @Test
  void a_hit_buzzes_once_briefly() {
    assertThat(Vibration.HIT.pattern()).containsExactly(new Milliseconds(40));
  }

  @Test
  void death_outweighs_everything_and_the_unselect_tick_nothing() {
    for (Vibration vibration : Vibration.values()) {
      assertThat(Vibration.DEATH.isAtLeastAsStrongAs(vibration)).isTrue();
      assertThat(vibration.isAtLeastAsStrongAs(Vibration.MENU_UNSELECT)).isTrue();
    }
    assertThat(Vibration.HIT.isAtLeastAsStrongAs(Vibration.BITE)).isFalse();
  }

  @Test
  void bumping_into_a_wall_is_felt_briefly() {
    assertThat(Vibration.accompanying(Sound.WALL_BUMP)).contains(Vibration.WALL_BUMP);
    assertThat(Vibration.WALL_BUMP.duration()).isEqualTo(new Milliseconds(30));
  }
}
