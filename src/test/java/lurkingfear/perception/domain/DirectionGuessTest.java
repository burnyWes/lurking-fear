package lurkingfear.perception.domain;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class DirectionGuessTest {

  @Test
  void deviation_is_positive_when_turned_too_far_right() {
    DirectionGuess guess = new DirectionGuess(new Angle(45), new Angle(60));

    assertThat(guess.deviation()).isEqualTo(new Angle(15));
  }

  @Test
  void deviation_wraps_across_the_back() {
    DirectionGuess guess = new DirectionGuess(new Angle(180), new Angle(-170));

    assertThat(guess.deviation().degrees()).isEqualTo(10);
  }

  @Test
  void front_target_answered_behind_is_a_confusion() {
    assertThat(new DirectionGuess(new Angle(30), new Angle(140)).isFrontBackConfusion()).isTrue();
  }

  @Test
  void back_target_answered_in_front_is_a_confusion() {
    assertThat(new DirectionGuess(new Angle(-135), new Angle(-40)).isFrontBackConfusion()).isTrue();
  }

  @Test
  void near_miss_is_no_confusion() {
    assertThat(new DirectionGuess(new Angle(30), new Angle(50)).isFrontBackConfusion()).isFalse();
  }

  @Test
  void side_target_cannot_be_confused() {
    assertThat(new DirectionGuess(new Angle(90), new Angle(120)).isFrontBackConfusion()).isFalse();
  }
}
