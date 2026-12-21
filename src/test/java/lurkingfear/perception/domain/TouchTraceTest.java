package lurkingfear.perception.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

import org.junit.jupiter.api.Test;

class TouchTraceTest {

  @Test
  void measures_travel_and_duration() {
    TouchTrace trace = new TouchTrace(new TouchSample(0, 0, 100), new TouchSample(30, 40, 350));

    assertThat(trace.travel()).isEqualTo(new Distance(50));
    assertThat(trace.duration()).isEqualTo(new Milliseconds(250));
  }

  @Test
  void rejects_end_before_start() {
    assertThatIllegalArgumentException()
        .isThrownBy(() -> new TouchTrace(new TouchSample(0, 0, 100), new TouchSample(0, 0, 99)));
  }
}
