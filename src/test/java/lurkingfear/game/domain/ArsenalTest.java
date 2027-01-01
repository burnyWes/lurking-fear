package lurkingfear.game.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Optional;
import org.junit.jupiter.api.Test;

class ArsenalTest {

  private static final Moment NOW = new Moment(1000);

  private final Arsenal arsenal = new Arsenal(Loadout.fresh());

  @Test
  void starts_with_the_pistol_drawn() {
    assertThat(arsenal.drawn()).isEqualTo(WeaponKind.PISTOL);
  }

  @Test
  void switches_between_pistol_and_shotgun() {
    assertThat(arsenal.switchWeapon(NOW)).contains(WeaponKind.SHOTGUN);
    assertThat(arsenal.drawn()).isEqualTo(WeaponKind.SHOTGUN);
    assertThat(arsenal.switchWeapon(after(1000))).contains(WeaponKind.PISTOL);
    assertThat(arsenal.drawn()).isEqualTo(WeaponKind.PISTOL);
  }

  @Test
  void the_new_weapon_is_ready_half_a_second_after_the_switch() {
    arsenal.switchWeapon(NOW);

    assertThat(arsenal.pullTrigger(after(499))).isEqualTo(TriggerPull.NOT_READY);
    assertThat(arsenal.reload(after(499))).isEqualTo(ReloadAttempt.NOT_READY);
    assertThat(arsenal.pullTrigger(after(500))).isEqualTo(TriggerPull.FIRED);
  }

  @Test
  void switching_again_restarts_the_half_second() {
    arsenal.switchWeapon(NOW);
    arsenal.switchWeapon(after(300));

    assertThat(arsenal.drawn()).isEqualTo(WeaponKind.PISTOL);
    assertThat(arsenal.pullTrigger(after(799))).isEqualTo(TriggerPull.NOT_READY);
    assertThat(arsenal.pullTrigger(after(800))).isEqualTo(TriggerPull.FIRED);
  }

  @Test
  void each_weapon_keeps_its_own_magazine() {
    fire(3, NOW);
    arsenal.switchWeapon(NOW);
    Moment shotgunReady = after(500);
    for (int round = 0; round < 6; round++) {
      Moment shot = shotgunReady.plus(new Milliseconds(2000L * round));
      assertThat(arsenal.pullTrigger(shot)).isEqualTo(TriggerPull.FIRED);
    }
    Moment back = after(30_000);
    arsenal.switchWeapon(back);

    Moment pistolReady = back.plus(new Milliseconds(500));
    fire(12, pistolReady);
    assertThat(arsenal.pullTrigger(pistolReady)).isEqualTo(TriggerPull.CLICKED_EMPTY);
  }

  @Test
  void switching_aborts_the_reload_of_the_weapon_put_away() {
    fire(15, NOW);
    arsenal.reload(NOW);
    arsenal.switchWeapon(after(1000));
    Moment back = after(2000);
    arsenal.switchWeapon(back);

    Moment pistolReady = after(10_000);
    assertThat(arsenal.pullTrigger(pistolReady)).isEqualTo(TriggerPull.CLICKED_EMPTY);
    assertThat(arsenal.reload(pistolReady)).isEqualTo(ReloadAttempt.STARTED);
  }

  @Test
  void the_shotgun_pump_goes_on_across_a_switch() {
    arsenal.switchWeapon(NOW);
    Moment shot = after(500);
    arsenal.pullTrigger(shot);
    arsenal.switchWeapon(after(600));
    arsenal.switchWeapon(after(1200));

    assertThat(arsenal.pullTrigger(after(2499))).isEqualTo(TriggerPull.NOT_READY);
    assertThat(arsenal.pullTrigger(after(2500))).isEqualTo(TriggerPull.FIRED);
  }

  @Test
  void reports_the_status_of_the_drawn_weapon() {
    fire(3, NOW);

    assertThat(arsenal.status(NOW)).isEqualTo(new WeaponStatus(WeaponKind.PISTOL, 12, false));
  }

  @Test
  void reports_the_new_weapon_right_after_a_switch() {
    fire(3, NOW);
    arsenal.reload(NOW);
    assertThat(arsenal.status(NOW)).isEqualTo(new WeaponStatus(WeaponKind.PISTOL, 12, true));

    arsenal.switchWeapon(after(100));

    assertThat(arsenal.status(after(100)))
        .isEqualTo(new WeaponStatus(WeaponKind.SHOTGUN, 6, false));
  }

  @Test
  void takes_over_the_drawn_weapon_and_both_magazines_of_a_loadout() {
    Arsenal carried = new Arsenal(new Loadout(WeaponKind.SHOTGUN, 6, 2, PlayerHealth.full()));

    assertThat(carried.status(NOW)).isEqualTo(new WeaponStatus(WeaponKind.SHOTGUN, 2, false));
    carried.switchWeapon(NOW);
    assertThat(carried.status(after(500))).isEqualTo(new WeaponStatus(WeaponKind.PISTOL, 6, false));
  }

  @Test
  void hands_back_its_loadout_with_the_health_given() {
    fire(3, NOW);
    arsenal.switchWeapon(NOW);

    assertThat(arsenal.loadout(after(500), new PlayerHealth(1), 0))
        .isEqualTo(new Loadout(WeaponKind.SHOTGUN, 12, 6, new PlayerHealth(1)));
  }

  @Test
  void counts_a_running_reload_as_done_in_the_loadout() {
    fire(3, NOW);
    arsenal.reload(NOW);

    assertThat(arsenal.loadout(after(100), PlayerHealth.full(), 0))
        .isEqualTo(new Loadout(WeaponKind.PISTOL, 15, 6, PlayerHealth.full()));
  }

  @Test
  void a_story_start_carries_only_the_pistol() {
    Arsenal story = new Arsenal(Loadout.storyStart());

    assertThat(story.hasSecondWeapon()).isFalse();
    assertThat(story.switchWeapon(NOW)).isEmpty();
    assertThat(story.drawn()).isEqualTo(WeaponKind.PISTOL);
  }

  @Test
  void reloading_takes_the_rounds_from_the_reserve_once_done() {
    Arsenal story = new Arsenal(storyLoadoutWithReserve(30));
    fireFrom(story, 10);

    story.reload(NOW);

    assertThat(story.status(after(100)))
        .isEqualTo(new WeaponStatus(WeaponKind.PISTOL, 5, true, Optional.of(30)));
    assertThat(story.status(after(3100)))
        .isEqualTo(new WeaponStatus(WeaponKind.PISTOL, 15, false, Optional.of(20)));
  }

  @Test
  void an_empty_reserve_only_clicks() {
    Arsenal story = new Arsenal(Loadout.storyStart());
    fireFrom(story, 15);

    assertThat(story.reload(NOW)).isEqualTo(ReloadAttempt.NO_RESERVE);
    assertThat(story.status(NOW).isExhausted()).isTrue();
  }

  @Test
  void hands_back_the_reserve_as_if_a_running_reload_were_done() {
    Arsenal story = new Arsenal(storyLoadoutWithReserve(30));
    fireFrom(story, 10);
    story.reload(NOW);

    assertThat(story.loadout(after(100), PlayerHealth.full(), 1))
        .isEqualTo(
            new Loadout(
                WeaponKind.PISTOL, 15, 0, PlayerHealth.full(), Reserve.limited(20, 0), false, 1));
  }

  private static Loadout storyLoadoutWithReserve(int pistolRounds) {
    return new Loadout(
        WeaponKind.PISTOL, 15, 0, PlayerHealth.full(), Reserve.limited(pistolRounds, 0), false, 0);
  }

  private static void fireFrom(Arsenal armed, int rounds) {
    for (int round = 0; round < rounds; round++) {
      assertThat(armed.pullTrigger(NOW)).isEqualTo(TriggerPull.FIRED);
    }
  }

  private void fire(int rounds, Moment when) {
    for (int round = 0; round < rounds; round++) {
      assertThat(arsenal.pullTrigger(when)).isEqualTo(TriggerPull.FIRED);
    }
  }

  private static Moment after(long millis) {
    return NOW.plus(new Milliseconds(millis));
  }
}
