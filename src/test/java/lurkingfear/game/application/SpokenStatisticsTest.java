package lurkingfear.game.application;

import static org.assertj.core.api.Assertions.assertThat;

import lurkingfear.game.domain.Milliseconds;
import lurkingfear.game.domain.RoundEnding;
import lurkingfear.game.domain.RoundStatistics;
import org.junit.jupiter.api.Test;

class SpokenStatisticsTest {

  @Test
  void sums_up_the_round_and_invites_to_the_main_menu() {
    assertThat(
            SpokenStatistics.of(
                new RoundStatistics(RoundEnding.CLEARED, 5, new Milliseconds(102_000), 23, 14, 3)))
        .isEqualTo(
            "Tutorial geschafft. 5 Zombies in 1 Minute 42. 23 Schüsse, 14 Treffer, davon 3"
                + " Kopfschüsse. Tippe, um das Hauptmenü zu öffnen.");
  }

  @Test
  void says_seconds_only_under_a_minute() {
    assertThat(
            SpokenStatistics.of(
                new RoundStatistics(RoundEnding.CLEARED, 5, new Milliseconds(42_400), 5, 5, 5)))
        .contains("5 Zombies in 42 Sekunden.");
  }

  @Test
  void says_whole_minutes_without_seconds() {
    assertThat(
            SpokenStatistics.of(
                new RoundStatistics(RoundEnding.CLEARED, 5, new Milliseconds(120_200), 5, 5, 5)))
        .contains("in 2 Minuten.");
  }

  @Test
  void uses_singular_for_one() {
    assertThat(
            SpokenStatistics.of(
                new RoundStatistics(RoundEnding.CLEARED, 1, new Milliseconds(61_000), 1, 1, 1)))
        .contains("1 Zombie in 1 Minute 1. 1 Schuss, 1 Treffer, davon 1 Kopfschuss.");
  }

  @Test
  void opens_with_death_when_the_player_was_killed() {
    assertThat(
            SpokenStatistics.of(
                new RoundStatistics(
                    RoundEnding.PLAYER_KILLED, 7, new Milliseconds(192_000), 40, 30, 4)))
        .isEqualTo(
            "Du bist tot. 7 Zombies in 3 Minuten 12. 40 Schüsse, 30 Treffer, davon 4"
                + " Kopfschüsse. Tippe, um das Hauptmenü zu öffnen.");
  }
}
