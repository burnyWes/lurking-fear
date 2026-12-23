package lurkingfear.game.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

class SpeechRateTest {

  @Test
  void lies_between_fifty_and_two_hundred_percent() {
    assertThatThrownBy(() -> new SpeechRate(40)).isInstanceOf(IllegalArgumentException.class);
    assertThatThrownBy(() -> new SpeechRate(210)).isInstanceOf(IllegalArgumentException.class);
    assertThat(new SpeechRate(50).percent()).isEqualTo(50);
    assertThat(new SpeechRate(200).percent()).isEqualTo(200);
  }

  @Test
  void moves_in_steps_of_ten_percent() {
    assertThatThrownBy(() -> new SpeechRate(115)).isInstanceOf(IllegalArgumentException.class);
    assertThat(SpeechRate.NORMAL.faster()).isEqualTo(new SpeechRate(110));
    assertThat(SpeechRate.NORMAL.slower()).isEqualTo(new SpeechRate(90));
  }

  @Test
  void stops_at_the_edges() {
    assertThat(new SpeechRate(200).faster()).isEqualTo(new SpeechRate(200));
    assertThat(new SpeechRate(50).slower()).isEqualTo(new SpeechRate(50));
  }

  @Test
  void normal_is_one_hundred_percent_and_the_browser_rate_one() {
    assertThat(SpeechRate.NORMAL).isEqualTo(new SpeechRate(100));
    assertThat(SpeechRate.NORMAL.factor()).isEqualTo(1.0);
    assertThat(new SpeechRate(150).factor()).isEqualTo(1.5);
  }
}
