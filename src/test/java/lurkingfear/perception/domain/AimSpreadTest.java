package lurkingfear.perception.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static org.assertj.core.api.Assertions.within;

import java.util.List;
import org.junit.jupiter.api.Test;

class AimSpreadTest {

  private final AimSpread spread =
      new AimSpread(List.of(new Angle(-4), new Angle(-2), new Angle(2), new Angle(8)));

  @Test
  void mean_absolute_deviation_ignores_direction() {
    assertThat(spread.meanAbsoluteDeviation()).isCloseTo(4, within(1e-9));
  }

  @Test
  void standard_deviation_measures_scatter_around_the_mean() {
    assertThat(spread.standardDeviation()).isCloseTo(Math.sqrt(21), within(1e-9));
  }

  @Test
  void median_absolute_deviation_holds_half_of_the_shots() {
    assertThat(spread.medianAbsoluteDeviation()).isCloseTo(3, within(1e-9));
  }

  @Test
  void handles_shots_across_the_back() {
    AimSpread behind = new AimSpread(List.of(new Angle(179).minus(new Angle(-179))));

    assertThat(behind.meanAbsoluteDeviation()).isCloseTo(2, within(1e-9));
  }

  @Test
  void needs_at_least_one_shot() {
    assertThatIllegalArgumentException().isThrownBy(() -> new AimSpread(List.of()));
  }
}
