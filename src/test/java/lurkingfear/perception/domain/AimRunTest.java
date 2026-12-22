package lurkingfear.perception.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalStateException;
import static org.assertj.core.api.Assertions.within;

import org.junit.jupiter.api.Test;

class AimRunTest {

  @Test
  void counts_remaining_shots() {
    AimRun run = new AimRun(new Angle(90), 3);
    run.shoot(new Angle(95));

    assertThat(run.remainingShots()).isEqualTo(2);
    assertThat(run.isFinished()).isFalse();
  }

  @Test
  void reports_signed_deviation_of_each_shot() {
    AimRun run = new AimRun(new Angle(90), 3);

    assertThat(run.shoot(new Angle(85))).isEqualTo(new Angle(-5));
  }

  @Test
  void finishes_after_last_shot_and_refuses_more() {
    AimRun run = new AimRun(new Angle(90), 1);
    run.shoot(new Angle(90));

    assertThat(run.isFinished()).isTrue();
    assertThatIllegalStateException().isThrownBy(() -> run.shoot(new Angle(90)));
  }

  @Test
  void spread_covers_all_shots() {
    AimRun run = new AimRun(new Angle(0), 4);
    run.shoot(new Angle(-4));
    run.shoot(new Angle(-2));
    run.shoot(new Angle(2));
    run.shoot(new Angle(8));

    assertThat(run.spread().meanAbsoluteDeviation()).isCloseTo(4, within(1e-9));
  }
}
