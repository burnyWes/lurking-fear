package lurkingfear.game.domain;

import static lurkingfear.game.domain.WeaponKind.PISTOL;
import static lurkingfear.game.domain.WeaponKind.SHOTGUN;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.Optional;
import org.junit.jupiter.api.Test;

class WeaponKindTest {

  private static final Distance TWO_METERS = new Distance(2);
  private static final Distance ARCADE_SPAWN_DISTANCE = new Distance(9.5);
  private static final Distance POINT_BLANK = new Distance(0.9);
  private static final Silhouette ZOMBIE = Silhouette.centered(0.6, 0.14);
  private static final Silhouette HEAD_TO_THE_RIGHT =
      new Silhouette(LateralSpan.centered(1.0), Optional.of(LateralSpan.around(0.43, 0.14)));
  private static final Silhouette HEADLESS =
      new Silhouette(LateralSpan.centered(0.4), Optional.empty());

  @Test
  void pistol_dead_center_is_critical() {
    assertThat(PISTOL.judge(new Angle(0), TWO_METERS, ZOMBIE)).isEqualTo(ShotOutcome.CRITICAL);
  }

  @Test
  void pistol_head_covers_about_two_degrees_at_two_meters() {
    assertThat(PISTOL.judge(new Angle(1.9), TWO_METERS, ZOMBIE)).isEqualTo(ShotOutcome.CRITICAL);
    assertThat(PISTOL.judge(new Angle(-1.9), TWO_METERS, ZOMBIE)).isEqualTo(ShotOutcome.CRITICAL);
    assertThat(PISTOL.judge(new Angle(2.1), TWO_METERS, ZOMBIE)).isEqualTo(ShotOutcome.HIT);
  }

  @Test
  void pistol_body_covers_about_eight_and_a_half_degrees_at_two_meters() {
    assertThat(PISTOL.judge(new Angle(8.5), TWO_METERS, ZOMBIE)).isEqualTo(ShotOutcome.HIT);
    assertThat(PISTOL.judge(new Angle(-8.5), TWO_METERS, ZOMBIE)).isEqualTo(ShotOutcome.HIT);
    assertThat(PISTOL.judge(new Angle(8.6), TWO_METERS, ZOMBIE)).isEqualTo(ShotOutcome.MISS);
  }

  @Test
  void pistol_targets_farther_away_are_narrower() {
    Distance tenMeters = new Distance(10);

    assertThat(PISTOL.judge(new Angle(0.6), tenMeters, ZOMBIE)).isEqualTo(ShotOutcome.HIT);
    assertThat(PISTOL.judge(new Angle(1.8), tenMeters, ZOMBIE)).isEqualTo(ShotOutcome.MISS);
  }

  @Test
  void pistol_is_never_critical_just_for_being_close() {
    assertThat(PISTOL.judge(new Angle(5), POINT_BLANK, ZOMBIE)).isEqualTo(ShotOutcome.HIT);
  }

  @Test
  void shotgun_spreads_three_degrees_beyond_the_body() {
    assertThat(SHOTGUN.judge(new Angle(4.5), ARCADE_SPAWN_DISTANCE, ZOMBIE))
        .isEqualTo(ShotOutcome.HIT);
    assertThat(SHOTGUN.judge(new Angle(-4.5), ARCADE_SPAWN_DISTANCE, ZOMBIE))
        .isEqualTo(ShotOutcome.HIT);
    assertThat(SHOTGUN.judge(new Angle(5.0), ARCADE_SPAWN_DISTANCE, ZOMBIE))
        .isEqualTo(ShotOutcome.MISS);
    assertThat(PISTOL.judge(new Angle(4.5), ARCADE_SPAWN_DISTANCE, ZOMBIE))
        .isEqualTo(ShotOutcome.MISS);
  }

  @Test
  void shotgun_dead_center_at_two_meters_is_no_headshot() {
    assertThat(SHOTGUN.judge(new Angle(0), TWO_METERS, ZOMBIE)).isEqualTo(ShotOutcome.HIT);
  }

  @Test
  void shotgun_hit_closer_than_one_meter_is_critical() {
    assertThat(SHOTGUN.judge(new Angle(0), new Distance(0.99), ZOMBIE))
        .isEqualTo(ShotOutcome.CRITICAL);
    assertThat(SHOTGUN.judge(new Angle(15), POINT_BLANK, ZOMBIE)).isEqualTo(ShotOutcome.CRITICAL);
  }

  @Test
  void shotgun_hit_at_exactly_one_meter_is_not_critical() {
    assertThat(SHOTGUN.judge(new Angle(0), new Distance(1.0), ZOMBIE)).isEqualTo(ShotOutcome.HIT);
  }

  @Test
  void shotgun_miss_at_point_blank_stays_a_miss() {
    assertThat(SHOTGUN.judge(new Angle(30), POINT_BLANK, ZOMBIE)).isEqualTo(ShotOutcome.MISS);
  }

  @Test
  void pistol_is_critical_only_where_an_offset_head_shows() {
    double headCenterAtTwoMeters = Math.toDegrees(Math.atan2(0.43, 2));

    assertThat(PISTOL.judge(new Angle(headCenterAtTwoMeters), TWO_METERS, HEAD_TO_THE_RIGHT))
        .isEqualTo(ShotOutcome.CRITICAL);
    assertThat(PISTOL.judge(new Angle(0), TWO_METERS, HEAD_TO_THE_RIGHT))
        .isEqualTo(ShotOutcome.HIT);
  }

  @Test
  void pistol_is_never_critical_against_a_hidden_head() {
    assertThat(PISTOL.judge(new Angle(0), TWO_METERS, HEADLESS)).isEqualTo(ShotOutcome.HIT);
  }

  @Test
  void shotgun_point_blank_stays_critical_against_a_hidden_head() {
    assertThat(SHOTGUN.judge(new Angle(0), POINT_BLANK, HEADLESS)).isEqualTo(ShotOutcome.CRITICAL);
  }

  @Test
  void pistol_holds_fifteen_rounds_reloads_in_three_point_one_seconds_and_fires_at_will() {
    assertThat(PISTOL.magazineCapacity()).isEqualTo(15);
    assertThat(PISTOL.reloadDuration()).isEqualTo(new Milliseconds(3100));
    assertThat(PISTOL.cycleTime()).isEqualTo(new Milliseconds(0));
    assertThat(PISTOL.damage()).isEqualTo(new Damage(1));
    assertThat(PISTOL.muzzleVelocity()).isEqualTo(new Speed(20));
  }

  @Test
  void shotgun_holds_six_rounds_reloads_in_six_point_two_seconds_and_pumps_for_three_point_three() {
    assertThat(SHOTGUN.magazineCapacity()).isEqualTo(6);
    assertThat(SHOTGUN.reloadDuration()).isEqualTo(new Milliseconds(6200));
    assertThat(SHOTGUN.cycleTime()).isEqualTo(new Milliseconds(3300));
    assertThat(SHOTGUN.damage()).isEqualTo(new Damage(3));
    assertThat(SHOTGUN.muzzleVelocity()).isEqualTo(new Speed(20));
  }

  @Test
  void each_weapon_sounds_like_itself() {
    assertThat(PISTOL.shotSound()).isEqualTo(Sound.PISTOL_SHOT);
    assertThat(PISTOL.emptySound()).isEqualTo(Sound.PISTOL_EMPTY);
    assertThat(PISTOL.switchSound()).isEqualTo(Sound.PISTOL_SWITCH);
    assertThat(PISTOL.magazineOutSound()).isEqualTo(Sound.PISTOL_MAGAZINE_OUT);
    assertThat(PISTOL.magazineInSound()).isEqualTo(Sound.PISTOL_MAGAZINE_IN);
    assertThat(SHOTGUN.shotSound()).isEqualTo(Sound.SHOTGUN_SHOT);
    assertThat(SHOTGUN.emptySound()).isEqualTo(Sound.SHOTGUN_EMPTY);
    assertThat(SHOTGUN.switchSound()).isEqualTo(Sound.SHOTGUN_SWITCH);
    assertThat(SHOTGUN.magazineOutSound()).isEqualTo(Sound.SHOTGUN_MAGAZINE_OUT);
    assertThat(SHOTGUN.magazineInSound()).isEqualTo(Sound.SHOTGUN_MAGAZINE_IN);
  }

  @Test
  void the_magazine_goes_in_so_that_its_sound_ends_as_the_weapon_is_ready() {
    assertThat(PISTOL.magazineInStart()).isEqualTo(new Milliseconds(1900));
    assertThat(SHOTGUN.magazineInStart()).isEqualTo(new Milliseconds(5000));
  }

  @Test
  void only_the_shotgun_charge_flies_on_through_its_targets() {
    assertThat(SHOTGUN.piercesTargets()).isTrue();
    assertThat(PISTOL.piercesTargets()).isFalse();
  }

  @Test
  void only_the_shotgun_knocks_its_target_back_one_and_a_half_meters() {
    assertThat(SHOTGUN.knockback()).isEqualTo(new Distance(1.5));
    assertThat(PISTOL.knockback()).isEqualTo(new Distance(0));
  }
}
