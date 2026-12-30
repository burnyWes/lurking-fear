package lurkingfear.game.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

import org.junit.jupiter.api.Test;

class HeadingReferenceTest {

  @Test
  void start_direction_is_straight_ahead() {
    HeadingReference reference = new HeadingReference(new Angle(123));

    assertThat(reference.headingOf(new Angle(123))).isEqualTo(new Heading(new Angle(0)));
  }

  @Test
  void heading_is_relative_to_start_across_the_seam() {
    HeadingReference reference = new HeadingReference(new Angle(170));

    assertThat(reference.headingOf(new Angle(-160)).direction().degrees())
        .isCloseTo(30, within(1e-9));
  }

  @Test
  void a_reference_facing_south_points_the_start_direction_south() {
    HeadingReference reference = new HeadingReference(new Angle(40), CompassDirection.SOUTH);

    assertThat(reference.headingOf(new Angle(40))).isEqualTo(new Heading(new Angle(180)));
    assertThat(reference.headingOf(new Angle(130)).direction().degrees())
        .isCloseTo(-90, within(1e-9));
  }

  @Test
  void a_reference_without_world_front_faces_north() {
    assertThat(new HeadingReference(new Angle(40)))
        .isEqualTo(new HeadingReference(new Angle(40), CompassDirection.NORTH));
  }
}
