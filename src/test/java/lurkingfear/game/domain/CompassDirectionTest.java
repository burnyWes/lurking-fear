package lurkingfear.game.domain;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class CompassDirectionTest {

  @Test
  void rounds_into_sectors_of_forty_five_degrees() {
    assertThat(CompassDirection.of(new Angle(0))).isEqualTo(CompassDirection.NORTH);
    assertThat(CompassDirection.of(new Angle(22))).isEqualTo(CompassDirection.NORTH);
    assertThat(CompassDirection.of(new Angle(23))).isEqualTo(CompassDirection.NORTH_EAST);
    assertThat(CompassDirection.of(new Angle(180))).isEqualTo(CompassDirection.SOUTH);
    assertThat(CompassDirection.of(new Angle(-180))).isEqualTo(CompassDirection.SOUTH);
    assertThat(CompassDirection.of(new Angle(-90))).isEqualTo(CompassDirection.WEST);
    assertThat(CompassDirection.of(new Angle(-40))).isEqualTo(CompassDirection.NORTH_WEST);
  }

  @Test
  void the_center_lies_in_the_middle_of_the_sector() {
    assertThat(CompassDirection.SOUTH_EAST.center()).isEqualTo(new Angle(135));
    assertThat(CompassDirection.WEST.center()).isEqualTo(new Angle(-90));
  }

  @Test
  void only_the_four_cardinal_points_are_main_directions() {
    assertThat(CompassDirection.NORTH.isMain()).isTrue();
    assertThat(CompassDirection.EAST.isMain()).isTrue();
    assertThat(CompassDirection.SOUTH.isMain()).isTrue();
    assertThat(CompassDirection.WEST.isMain()).isTrue();
    assertThat(CompassDirection.NORTH_EAST.isMain()).isFalse();
    assertThat(CompassDirection.SOUTH_WEST.isMain()).isFalse();
  }
}
