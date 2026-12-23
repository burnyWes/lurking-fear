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

  private static Bullet aimedAt(Angle aim) {
    return new Bullet(MUZZLE, aim, FIRED, new Speed(20), WALL_HIT);
  }
}
