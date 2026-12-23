package lurkingfear.game.domain;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class PistolTest {

  private static final Moment NOW = new Moment(1000);

  private final Pistol pistol = new Pistol();

  @Test
  void fires_fifteen_rounds_then_only_clicks() {
    for (int round = 0; round < 15; round++) {
      assertThat(pistol.pullTrigger(NOW)).isEqualTo(TriggerPull.FIRED);
    }

    assertThat(pistol.pullTrigger(NOW)).isEqualTo(TriggerPull.CLICKED_EMPTY);
  }

  @Test
  void fires_bullets_at_twenty_meters_per_second() {
    assertThat(pistol.muzzleVelocity()).isEqualTo(new Speed(20));
  }

  @Test
  void refuses_to_reload_a_full_magazine() {
    assertThat(pistol.reload(NOW)).isEqualTo(ReloadAttempt.MAGAZINE_ALREADY_FULL);
  }

  @Test
  void cannot_fire_while_reloading() {
    pistol.pullTrigger(NOW);

    assertThat(pistol.reload(NOW)).isEqualTo(ReloadAttempt.STARTED);
    assertThat(pistol.pullTrigger(NOW.plus(new Milliseconds(3099))))
        .isEqualTo(TriggerPull.BLOCKED_BY_RELOAD);
  }

  @Test
  void ignores_a_second_reload_while_reloading() {
    pistol.pullTrigger(NOW);
    pistol.reload(NOW);

    assertThat(pistol.reload(NOW.plus(new Milliseconds(1000))))
        .isEqualTo(ReloadAttempt.ALREADY_RELOADING);
  }

  @Test
  void has_a_full_magazine_after_three_point_one_seconds() {
    emptyMagazine();
    pistol.reload(NOW);
    Moment reloaded = NOW.plus(new Milliseconds(3100));

    for (int round = 0; round < 15; round++) {
      assertThat(pistol.pullTrigger(reloaded)).isEqualTo(TriggerPull.FIRED);
    }
    assertThat(pistol.pullTrigger(reloaded)).isEqualTo(TriggerPull.CLICKED_EMPTY);
  }

  @Test
  void a_finished_reload_leaves_the_magazine_full() {
    pistol.pullTrigger(NOW);
    pistol.reload(NOW);

    assertThat(pistol.reload(NOW.plus(new Milliseconds(3100))))
        .isEqualTo(ReloadAttempt.MAGAZINE_ALREADY_FULL);
  }

  private void emptyMagazine() {
    for (int round = 0; round < 15; round++) {
      pistol.pullTrigger(NOW);
    }
  }
}
