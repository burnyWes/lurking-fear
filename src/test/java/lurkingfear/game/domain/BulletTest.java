package lurkingfear.game.domain;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class BulletTest {

  private static final Position MUZZLE = new Position(1.5, 0.5);
  private static final Position TARGET = new Position(1.5, 2.5);
  private static final Moment FIRED = new Moment(1000);

  private final Bullet bullet = new Bullet(MUZZLE, new Angle(0), FIRED, new Speed(20));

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
  void has_flown_beyond_a_span_once_it_travelled_further() {
    Distance span = new Distance(2);

    assertThat(bullet.hasFlownBeyond(span, FIRED.plus(new Milliseconds(100)))).isFalse();
    assertThat(bullet.hasFlownBeyond(span, FIRED.plus(new Milliseconds(101)))).isTrue();
  }

  @Test
  void is_judged_by_its_aim_against_the_target() {
    assertThat(bullet.outcomeAgainst(TARGET)).isEqualTo(ShotOutcome.CRITICAL);
    assertThat(new Bullet(MUZZLE, new Angle(5), FIRED, new Speed(20)).outcomeAgainst(TARGET))
        .isEqualTo(ShotOutcome.HIT);
    assertThat(new Bullet(MUZZLE, new Angle(30), FIRED, new Speed(20)).outcomeAgainst(TARGET))
        .isEqualTo(ShotOutcome.MISS);
  }
}
