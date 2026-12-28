package lurkingfear.game.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static org.assertj.core.api.Assertions.within;

import java.util.List;
import org.junit.jupiter.api.Test;

class ShareTest {

  @Test
  void a_part_of_a_whole_is_its_fraction() {
    assertThat(Share.of(3, 4)).isEqualTo(new Share(0.75));
  }

  @Test
  void a_share_of_nothing_is_undefined() {
    assertThatIllegalArgumentException().isThrownBy(() -> Share.of(0, 0));
  }

  @Test
  void a_share_lies_between_none_and_all() {
    assertThatIllegalArgumentException().isThrownBy(() -> new Share(-0.01));
    assertThatIllegalArgumentException().isThrownBy(() -> new Share(1.01));
    assertThatIllegalArgumentException().isThrownBy(() -> Share.of(5, 4));
  }

  @Test
  void the_whole_percent_is_rounded_down() {
    assertThat(new Share(0.896).wholePercent()).isEqualTo(89);
    assertThat(new Share(1.0).wholePercent()).isEqualTo(100);
    assertThat(new Share(0).wholePercent()).isZero();
    assertThat(Share.of(68, 100).wholePercent()).isEqualTo(68);
  }

  @Test
  void the_average_weighs_every_share_alike() {
    assertThat(Share.average(List.of(new Share(0.76), new Share(0.61), new Share(1.0))).value())
        .isCloseTo(0.79, within(0.0001));
  }

  @Test
  void an_average_needs_shares() {
    assertThatIllegalArgumentException().isThrownBy(() -> Share.average(List.of()));
  }
}
