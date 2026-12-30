package lurkingfear.game.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

import org.junit.jupiter.api.Test;

class AngleTest {

  @Test
  void keeps_angles_within_half_turn() {
    assertThat(new Angle(90).degrees()).isEqualTo(90);
    assertThat(new Angle(-90).degrees()).isEqualTo(-90);
  }

  @Test
  void normalizes_beyond_half_turn() {
    assertThat(new Angle(270).degrees()).isEqualTo(-90);
    assertThat(new Angle(-270).degrees()).isEqualTo(90);
    assertThat(new Angle(720).degrees()).isEqualTo(0);
  }

  @Test
  void represents_straight_back_as_plus_180() {
    assertThat(new Angle(180).degrees()).isEqualTo(180);
    assertThat(new Angle(-180).degrees()).isEqualTo(180);
  }

  @Test
  void measures_difference_across_the_back() {
    assertThat(new Angle(-170).minus(new Angle(170)).degrees()).isCloseTo(20, within(1e-9));
    assertThat(new Angle(170).minus(new Angle(-170)).degrees()).isCloseTo(-20, within(1e-9));
  }

  @Test
  void measures_magnitude_without_sign() {
    assertThat(new Angle(-30).magnitude()).isEqualTo(30);
  }

  @Test
  void reduced_by_some_degrees_comes_closer_to_zero_from_either_side() {
    assertThat(new Angle(2.5).reducedBy(0.3).degrees()).isCloseTo(2.2, within(1e-9));
    assertThat(new Angle(-2.5).reducedBy(0.3).degrees()).isCloseTo(-2.2, within(1e-9));
  }

  @Test
  void reduced_by_more_than_its_size_stops_at_zero() {
    assertThat(new Angle(0.2).reducedBy(0.3).degrees()).isZero();
    assertThat(new Angle(-0.2).reducedBy(0.3).magnitude()).isZero();
  }

  @Test
  void the_opposite_points_the_other_way() {
    assertThat(new Angle(0).opposite()).isEqualTo(new Angle(180));
    assertThat(new Angle(90).opposite()).isEqualTo(new Angle(-90));
    assertThat(new Angle(-90).opposite()).isEqualTo(new Angle(90));
    assertThat(new Angle(180).opposite()).isEqualTo(new Angle(0));
  }

  @Test
  void plus_adds_and_wraps_around_the_back() {
    assertThat(new Angle(30).plus(new Angle(60))).isEqualTo(new Angle(90));
    assertThat(new Angle(170).plus(new Angle(30)).degrees()).isCloseTo(-160, within(1e-9));
  }
}
