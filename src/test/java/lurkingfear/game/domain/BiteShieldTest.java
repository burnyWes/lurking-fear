package lurkingfear.game.domain;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class BiteShieldTest {

  private static final Moment RAISED = new Moment(0);
  private static final Moment LAST_MOMENT = new Moment(999);

  private final BiteShield ahead = BiteShield.raisedAgainst(new Angle(0), RAISED);

  @Test
  void covers_forty_five_degrees_to_either_side() {
    assertThat(ahead.covers(new Angle(0), LAST_MOMENT)).isTrue();
    assertThat(ahead.covers(new Angle(45), LAST_MOMENT)).isTrue();
    assertThat(ahead.covers(new Angle(-45), LAST_MOMENT)).isTrue();
  }

  @Test
  void leaves_other_directions_open() {
    assertThat(ahead.covers(new Angle(46), LAST_MOMENT)).isFalse();
    assertThat(ahead.covers(new Angle(180), LAST_MOMENT)).isFalse();
  }

  @Test
  void lasts_one_second() {
    assertThat(ahead.covers(new Angle(0), new Moment(1000))).isFalse();
  }

  @Test
  void covers_across_the_turn_from_left_to_right_behind() {
    BiteShield behindRight = BiteShield.raisedAgainst(new Angle(170), RAISED);

    assertThat(behindRight.covers(new Angle(-170), LAST_MOMENT)).isTrue();
  }

  @Test
  void has_lapsed_once_it_no_longer_covers_anything() {
    assertThat(ahead.hasLapsedBy(LAST_MOMENT)).isFalse();
    assertThat(ahead.hasLapsedBy(new Moment(1000))).isTrue();
  }
}
