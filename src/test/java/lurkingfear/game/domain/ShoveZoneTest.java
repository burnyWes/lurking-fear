package lurkingfear.game.domain;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class ShoveZoneTest {

  private static final Position PLAYER = new Position(10, 10);

  private final ShoveZone ahead = ShoveZone.around(PLAYER, new Position(10, 10.5));

  @Test
  void reaches_the_biter_itself() {
    assertThat(ahead.reaches(new Position(10, 10.5))).isTrue();
  }

  @Test
  void reaches_one_and_a_half_meters_from_the_player() {
    assertThat(ahead.reaches(new Position(10, 11.5))).isTrue();
    assertThat(ahead.reaches(new Position(10, 11.51))).isFalse();
  }

  @Test
  void reaches_sixty_degrees_to_either_side_of_the_biter() {
    assertThat(ahead.reaches(atBearing(59.9))).isTrue();
    assertThat(ahead.reaches(atBearing(-59.9))).isTrue();
    assertThat(ahead.reaches(atBearing(61))).isFalse();
    assertThat(ahead.reaches(atBearing(180))).isFalse();
  }

  @Test
  void reaches_across_the_turn_behind_the_player() {
    ShoveZone behindRight = ShoveZone.around(PLAYER, atBearing(170));

    assertThat(behindRight.reaches(atBearing(-150))).isTrue();
  }

  private static Position atBearing(double degrees) {
    double radians = Math.toRadians(degrees);
    return new Position(10 + Math.sin(radians), 10 + Math.cos(radians));
  }
}
