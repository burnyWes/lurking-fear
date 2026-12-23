package lurkingfear.game.domain;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class BulletTest {

  private static final Position MUZZLE = new Position(1.5, 0.5);
  private static final Position TARGET = new Position(1.5, 2.5);
  private static final Position WALL_HIT = new Position(1.5, 3.0);
  private static final Moment FIRED = new Moment(1000);

  private final Bullet bullet = aimedAt(new Angle(0));

  @Test
  void has_not_moved_when_fired() {
    assertThat(bullet.travelledBy(FIRED)).isEqualTo(new Distance(0));
  }

  @Test
  void has_travelled_two_meters_after_a_tenth_of_a_second() {
    assertThat(bullet.travelledBy(FIRED.plus(new Milliseconds(100)))).isEqualTo(new Distance(2));
  }

  @Test
  void flies_as_fast_as_its_weapon_fires() {
    Bullet charge = shotgunChargeAimedAt(new Angle(0), TARGET);

    assertThat(charge.travelledBy(FIRED.plus(new Milliseconds(1000))))
        .isEqualTo(WeaponKind.SHOTGUN.muzzleVelocity().over(new Milliseconds(1000)));
  }

  @Test
  void reaches_a_target_once_it_has_covered_the_distance() {
    assertThat(bullet.hasReached(TARGET, FIRED.plus(new Milliseconds(99)))).isFalse();
    assertThat(bullet.hasReached(TARGET, FIRED.plus(new Milliseconds(100)))).isTrue();
  }

  @Test
  void reaches_the_wall_once_it_has_covered_the_distance() {
    assertThat(bullet.hasReachedWall(FIRED.plus(new Milliseconds(124)))).isFalse();
    assertThat(bullet.hasReachedWall(FIRED.plus(new Milliseconds(125)))).isTrue();
  }

  @Test
  void is_not_past_its_target_when_fired() {
    assertThat(bullet.pastTarget()).isFalse();
  }

  @Test
  void keeps_flying_past_its_target() {
    Bullet passed = bullet.passedTarget();

    assertThat(passed.pastTarget()).isTrue();
    assertThat(passed.wallHit()).isEqualTo(WALL_HIT);
    assertThat(passed.fired()).isEqualTo(FIRED);
  }

  @Test
  void is_aimed_past_the_wall_when_the_wall_is_closer_than_the_target() {
    assertThat(bullet.isAimedPastWall(TARGET)).isFalse();
    assertThat(bullet.isAimedPastWall(new Position(1.5, 4.0))).isTrue();
  }

  @Test
  void arrives_at_a_target_in_front_of_the_wall_once() {
    Moment arrival = FIRED.plus(new Milliseconds(100));
    Position behindTheWall = new Position(1.5, 4.0);

    assertThat(bullet.hasArrivedAt(TARGET, FIRED.plus(new Milliseconds(99)))).isFalse();
    assertThat(bullet.hasArrivedAt(TARGET, arrival)).isTrue();
    assertThat(bullet.passedTarget().hasArrivedAt(TARGET, arrival)).isFalse();
    assertThat(bullet.hasArrivedAt(behindTheWall, FIRED.plus(new Milliseconds(500)))).isFalse();
  }

  @Test
  void is_judged_by_its_aim_against_the_target() {
    assertThat(bullet.outcomeAgainst(TARGET)).isEqualTo(ShotOutcome.CRITICAL);
    assertThat(aimedAt(new Angle(5)).outcomeAgainst(TARGET)).isEqualTo(ShotOutcome.HIT);
    assertThat(aimedAt(new Angle(30)).outcomeAgainst(TARGET)).isEqualTo(ShotOutcome.MISS);
  }

  @Test
  void a_shotgun_charge_is_judged_by_the_shotgun_spread() {
    Position arcadeSpawn = new Position(1.5, 10.0);

    assertThat(shotgunChargeAimedAt(new Angle(4.5), arcadeSpawn).outcomeAgainst(arcadeSpawn))
        .isEqualTo(ShotOutcome.HIT);
  }

  @Test
  void a_pistol_bullet_gets_stuck_in_what_it_hits() {
    assertThat(bullet.piercesTargets()).isFalse();
  }

  @Test
  void a_shotgun_charge_flies_on_past_what_it_struck() {
    Bullet charge = shotgunChargeAimedAt(new Angle(0), WALL_HIT);

    Bullet flyingOn = charge.afterStrike();

    assertThat(charge.piercesTargets()).isTrue();
    assertThat(flyingOn.pastTarget()).isTrue();
    assertThat(flyingOn.struck()).isTrue();
    assertThat(flyingOn.fired()).isEqualTo(FIRED);
    assertThat(flyingOn.wallHit()).isEqualTo(WALL_HIT);
  }

  @Test
  void only_a_bullet_that_struck_nothing_is_heard_at_the_wall() {
    Bullet charge = shotgunChargeAimedAt(new Angle(0), WALL_HIT);

    assertThat(charge.bringsWallImpact()).isTrue();
    assertThat(charge.passedTarget().bringsWallImpact()).isTrue();
    assertThat(charge.afterStrike().bringsWallImpact()).isFalse();
  }

  private static Bullet aimedAt(Angle aim) {
    return new Bullet(MUZZLE, aim, FIRED, WeaponKind.PISTOL, WALL_HIT);
  }

  private static Bullet shotgunChargeAimedAt(Angle aim, Position wallHit) {
    return new Bullet(MUZZLE, aim, FIRED, WeaponKind.SHOTGUN, wallHit);
  }
}
