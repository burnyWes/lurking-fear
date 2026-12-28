package lurkingfear.game.domain;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class WalkDirectionTest {

  private static final Angle EAST = new Angle(90);
  private static final Angle WEST = new Angle(-90);
  private static final Speed WALKING_PACE = new Speed(1);

  @Test
  void forward_heads_where_the_player_aims() {
    assertThat(WalkDirection.FORWARD.heading(EAST)).isEqualTo(EAST);
  }

  @Test
  void backward_heads_away_from_where_the_player_aims() {
    assertThat(WalkDirection.BACKWARD.heading(EAST)).isEqualTo(WEST);
  }

  @Test
  void forward_keeps_the_walking_pace_and_backward_halves_it() {
    assertThat(WalkDirection.FORWARD.paceFrom(WALKING_PACE)).isEqualTo(WALKING_PACE);
    assertThat(WalkDirection.BACKWARD.paceFrom(WALKING_PACE)).isEqualTo(new Speed(0.5));
  }

  @Test
  void forward_steps_every_half_second_and_backward_every_three_quarters() {
    assertThat(WalkDirection.FORWARD.stepInterval()).isEqualTo(new Milliseconds(500));
    assertThat(WalkDirection.BACKWARD.stepInterval()).isEqualTo(new Milliseconds(750));
  }
}
