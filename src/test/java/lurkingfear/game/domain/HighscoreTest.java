package lurkingfear.game.domain;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class HighscoreTest {

  private static final CalendarDate ACHIEVED_ON = new CalendarDate(23, 12, 2026);
  private static final Highscore TWENTY_IN_FOUR_MINUTES =
      new Highscore(roundWith(20, 240_000), ACHIEVED_ON);

  @Test
  void is_beaten_by_more_kills_even_in_a_longer_round() {
    assertThat(TWENTY_IN_FOUR_MINUTES.isBeatenBy(roundWith(21, 600_000))).isTrue();
  }

  @Test
  void is_not_beaten_by_fewer_kills_even_in_a_shorter_round() {
    assertThat(TWENTY_IN_FOUR_MINUTES.isBeatenBy(roundWith(19, 60_000))).isFalse();
  }

  @Test
  void is_beaten_by_as_many_kills_in_a_shorter_round() {
    assertThat(TWENTY_IN_FOUR_MINUTES.isBeatenBy(roundWith(20, 239_999))).isTrue();
  }

  @Test
  void stays_against_as_many_kills_in_the_same_or_a_longer_round() {
    assertThat(TWENTY_IN_FOUR_MINUTES.isBeatenBy(roundWith(20, 240_000))).isFalse();
    assertThat(TWENTY_IN_FOUR_MINUTES.isBeatenBy(roundWith(20, 240_001))).isFalse();
  }

  private static RoundStatistics roundWith(int zombiesKilled, long durationMillis) {
    return new RoundStatistics(
        RoundEnding.PLAYER_KILLED,
        Kills.none().plus(EnemyKind.ZOMBIE, zombiesKilled),
        new Milliseconds(durationMillis),
        50,
        40,
        5);
  }
}
