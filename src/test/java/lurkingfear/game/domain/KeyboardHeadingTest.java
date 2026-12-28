package lurkingfear.game.domain;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class KeyboardHeadingTest {

  private final KeyboardHeading heading = new KeyboardHeading();

  @Test
  void starts_facing_zero() {
    assertThat(heading.currentFacing()).isEqualTo(new Angle(0));
  }

  @Test
  void turning_by_wraps_around() {
    heading.turnBy(new Angle(-10));

    heading.turnBy(new Angle(30));

    assertThat(heading.currentFacing()).isEqualTo(new Angle(20));
  }

  @Test
  void turning_left_and_right_by_an_angle() {
    heading.turn(Turn.RIGHT, new Angle(45));
    assertThat(heading.currentFacing()).isEqualTo(new Angle(45));

    heading.turn(Turn.LEFT, new Angle(135));
    assertThat(heading.currentFacing()).isEqualTo(new Angle(-90));
  }

  @Test
  void faces_an_earlier_direction_again() {
    heading.turnBy(new Angle(60));

    heading.faceAgain(new Angle(-30));

    assertThat(heading.currentFacing()).isEqualTo(new Angle(-30));
  }
}
