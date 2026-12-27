package lurkingfear.game.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

class FirearmTest {

  private static final Moment NOW = new Moment(1000);

  private final Firearm pistol = new Firearm(WeaponKind.PISTOL);
  private final Firearm shotgun = new Firearm(WeaponKind.SHOTGUN);

  @Test
  void knows_its_kind() {
    assertThat(pistol.kind()).isEqualTo(WeaponKind.PISTOL);
    assertThat(shotgun.kind()).isEqualTo(WeaponKind.SHOTGUN);
  }

  @Test
  void fires_fifteen_rounds_then_only_clicks() {
    for (int round = 0; round < 15; round++) {
      assertThat(pistol.pullTrigger(NOW)).isEqualTo(TriggerPull.FIRED);
    }

    assertThat(pistol.pullTrigger(NOW)).isEqualTo(TriggerPull.CLICKED_EMPTY);
  }

  @Test
  void the_pistol_fires_twice_in_the_same_moment() {
    assertThat(pistol.pullTrigger(NOW)).isEqualTo(TriggerPull.FIRED);
    assertThat(pistol.pullTrigger(NOW)).isEqualTo(TriggerPull.FIRED);
  }

  @Test
  void refuses_to_reload_a_full_magazine() {
    assertThat(pistol.reload(NOW)).isEqualTo(ReloadAttempt.MAGAZINE_ALREADY_FULL);
  }

  @Test
  void cannot_fire_while_reloading() {
    pistol.pullTrigger(NOW);

    assertThat(pistol.reload(NOW)).isEqualTo(ReloadAttempt.STARTED);
    assertThat(pistol.pullTrigger(after(3099))).isEqualTo(TriggerPull.BLOCKED_BY_RELOAD);
  }

  @Test
  void ignores_a_second_reload_while_reloading() {
    pistol.pullTrigger(NOW);
    pistol.reload(NOW);

    assertThat(pistol.reload(after(1000))).isEqualTo(ReloadAttempt.ALREADY_RELOADING);
  }

  @Test
  void has_a_full_magazine_after_three_point_one_seconds() {
    emptyMagazine(pistol, 15);
    pistol.reload(NOW);
    Moment reloaded = after(3100);

    for (int round = 0; round < 15; round++) {
      assertThat(pistol.pullTrigger(reloaded)).isEqualTo(TriggerPull.FIRED);
    }
    assertThat(pistol.pullTrigger(reloaded)).isEqualTo(TriggerPull.CLICKED_EMPTY);
  }

  @Test
  void a_finished_reload_leaves_the_magazine_full() {
    pistol.pullTrigger(NOW);
    pistol.reload(NOW);

    assertThat(pistol.reload(after(3100))).isEqualTo(ReloadAttempt.MAGAZINE_ALREADY_FULL);
  }

  @Test
  void the_shotgun_fires_six_rounds_then_only_clicks() {
    Moment shot = NOW;
    for (int round = 0; round < 6; round++) {
      assertThat(shotgun.pullTrigger(shot)).isEqualTo(TriggerPull.FIRED);
      shot = shot.plus(WeaponKind.SHOTGUN.cycleTime());
    }

    assertThat(shotgun.pullTrigger(shot)).isEqualTo(TriggerPull.CLICKED_EMPTY);
  }

  @Test
  void the_shotgun_is_not_ready_again_until_three_point_three_seconds_after_a_shot() {
    shotgun.pullTrigger(NOW);

    assertThat(shotgun.pullTrigger(after(3299))).isEqualTo(TriggerPull.NOT_READY);
    assertThat(shotgun.pullTrigger(after(3300))).isEqualTo(TriggerPull.FIRED);
  }

  @Test
  void the_shotgun_reloads_during_the_pump_and_fires_once_both_are_done() {
    shotgun.pullTrigger(NOW);

    assertThat(shotgun.reload(NOW)).isEqualTo(ReloadAttempt.STARTED);
    assertThat(shotgun.pullTrigger(after(3300))).isEqualTo(TriggerPull.BLOCKED_BY_RELOAD);
    assertThat(shotgun.pullTrigger(after(6200))).isEqualTo(TriggerPull.FIRED);
  }

  @Test
  void the_shotgun_magazine_is_full_after_six_point_two_seconds() {
    shotgun.pullTrigger(NOW);
    shotgun.reload(NOW);

    assertThat(shotgun.reload(after(6199))).isEqualTo(ReloadAttempt.ALREADY_RELOADING);
    assertThat(shotgun.reload(after(6200))).isEqualTo(ReloadAttempt.MAGAZINE_ALREADY_FULL);
  }

  @Test
  void an_aborted_reload_leaves_the_magazine_as_it_was() {
    emptyMagazine(pistol, 15);
    pistol.reload(NOW);

    pistol.abortReload(after(3000));

    assertThat(pistol.pullTrigger(after(3100))).isEqualTo(TriggerPull.CLICKED_EMPTY);
    assertThat(pistol.reload(after(3100))).isEqualTo(ReloadAttempt.STARTED);
  }

  @Test
  void a_reload_finished_before_the_abort_is_kept() {
    emptyMagazine(pistol, 15);
    pistol.reload(NOW);

    pistol.abortReload(after(3100));

    assertThat(pistol.reload(after(3100))).isEqualTo(ReloadAttempt.MAGAZINE_ALREADY_FULL);
  }

  @Test
  void counts_the_rounds_left_in_the_magazine() {
    assertThat(pistol.roundsInMagazine(NOW)).isEqualTo(15);

    emptyMagazine(pistol, 3);

    assertThat(pistol.roundsInMagazine(NOW)).isEqualTo(12);
    assertThat(pistol.isReloading(NOW)).isFalse();
  }

  @Test
  void is_reloading_until_the_magazine_is_full_again() {
    emptyMagazine(pistol, 3);
    pistol.reload(NOW);

    assertThat(pistol.isReloading(after(3099))).isTrue();
    assertThat(pistol.isReloading(after(3100))).isFalse();
    assertThat(pistol.roundsInMagazine(after(3100))).isEqualTo(15);
  }

  @Test
  void starts_with_the_rounds_it_is_given() {
    Firearm halfEmpty = new Firearm(WeaponKind.PISTOL, 6);

    assertThat(halfEmpty.roundsInMagazine(NOW)).isEqualTo(6);
    assertThat(halfEmpty.reload(NOW)).isEqualTo(ReloadAttempt.STARTED);
  }

  @Test
  void rejects_more_rounds_than_the_magazine_holds() {
    assertThatThrownBy(() -> new Firearm(WeaponKind.SHOTGUN, 7))
        .isInstanceOf(IllegalArgumentException.class);
  }

  @Test
  void counts_a_running_reload_as_done_once_reloaded() {
    emptyMagazine(pistol, 3);
    assertThat(pistol.roundsOnceReloaded(NOW)).isEqualTo(12);

    pistol.reload(NOW);

    assertThat(pistol.roundsOnceReloaded(after(1))).isEqualTo(15);
    assertThat(pistol.roundsInMagazine(after(1))).isEqualTo(12);
  }

  private static void emptyMagazine(Firearm firearm, int rounds) {
    for (int round = 0; round < rounds; round++) {
      firearm.pullTrigger(NOW);
    }
  }

  private static Moment after(long millis) {
    return NOW.plus(new Milliseconds(millis));
  }
}
