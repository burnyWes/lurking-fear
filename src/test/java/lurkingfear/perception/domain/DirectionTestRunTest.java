package lurkingfear.perception.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalStateException;
import static org.assertj.core.api.Assertions.within;

import java.util.List;
import org.junit.jupiter.api.Test;

class DirectionTestRunTest {

  @Test
  void offers_eight_evenly_spread_directions() {
    assertThat(DirectionTestRun.EIGHT_DIRECTIONS)
        .extracting(Angle::degrees)
        .containsExactly(0.0, 45.0, 90.0, 135.0, 180.0, -135.0, -90.0, -45.0);
  }

  @Test
  void walks_through_targets_in_order() {
    DirectionTestRun run = new DirectionTestRun(List.of(new Angle(0), new Angle(90)));

    assertThat(run.currentTarget()).isEqualTo(new Angle(0));
    run.record(new Angle(10));
    assertThat(run.currentTarget()).isEqualTo(new Angle(90));
    assertThat(run.isFinished()).isFalse();
    run.record(new Angle(80));
    assertThat(run.isFinished()).isTrue();
  }

  @Test
  void summarizes_deviation_and_confusions() {
    DirectionTestRun run =
        new DirectionTestRun(List.of(new Angle(0), new Angle(90), new Angle(30)));
    run.record(new Angle(10));
    run.record(new Angle(70));
    run.record(new Angle(150));

    DirectionTestResult result = run.result();

    assertThat(result.meanDeviation()).isCloseTo(50, within(1e-9));
    assertThat(result.meanDeviationWithoutConfusions()).isCloseTo(15, within(1e-9));
    assertThat(result.confusions()).isEqualTo(1);
  }

  @Test
  void refuses_guesses_after_the_last_target() {
    DirectionTestRun run = new DirectionTestRun(List.of(new Angle(0)));
    run.record(new Angle(0));

    assertThatIllegalStateException().isThrownBy(() -> run.record(new Angle(0)));
  }
}
