package lurkingfear.game.domain;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class RankTest {

  @Test
  void each_threshold_belongs_to_the_better_rank() {
    assertThat(Rank.of(new Share(1.0))).isEqualTo(Rank.S);
    assertThat(Rank.of(new Share(0.90))).isEqualTo(Rank.S);
    assertThat(Rank.of(new Share(0.8999))).isEqualTo(Rank.A);
    assertThat(Rank.of(new Share(0.75))).isEqualTo(Rank.A);
    assertThat(Rank.of(new Share(0.7499))).isEqualTo(Rank.B);
    assertThat(Rank.of(new Share(0.60))).isEqualTo(Rank.B);
    assertThat(Rank.of(new Share(0.5999))).isEqualTo(Rank.C);
    assertThat(Rank.of(new Share(0.40))).isEqualTo(Rank.C);
    assertThat(Rank.of(new Share(0.3999))).isEqualTo(Rank.D);
    assertThat(Rank.of(new Share(0))).isEqualTo(Rank.D);
  }

  @Test
  void a_rank_is_spoken_and_shown_as_its_letter() {
    assertThat(Rank.S.letter()).isEqualTo("S");
    assertThat(Rank.A.letter()).isEqualTo("A");
    assertThat(Rank.D.letter()).isEqualTo("D");
  }
}
