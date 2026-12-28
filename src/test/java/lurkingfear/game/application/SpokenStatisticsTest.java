package lurkingfear.game.application;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Optional;
import lurkingfear.game.domain.EnemyKind;
import lurkingfear.game.domain.Kills;
import lurkingfear.game.domain.Milliseconds;
import lurkingfear.game.domain.Mood;
import lurkingfear.game.domain.RandomRanking;
import lurkingfear.game.domain.RoundEnding;
import lurkingfear.game.domain.RoundStatistics;
import lurkingfear.game.domain.Share;
import lurkingfear.game.domain.StoryLevel;
import lurkingfear.game.domain.ZombieCount;
import org.junit.jupiter.api.Test;

class SpokenStatisticsTest {

  @Test
  void sums_up_the_round_and_invites_to_the_main_menu() {
    assertThat(
            SpokenStatistics.of(
                    new RoundStatistics(
                        RoundEnding.CLEARED,
                        Kills.none().plus(EnemyKind.ZOMBIE, 5),
                        new Milliseconds(102_000),
                        23,
                        14,
                        3),
                    false,
                    Mood.SCARY,
                    new PlayedLevel.Arcade(),
                    ControlScheme.TOUCH)
                .text())
        .isEqualTo(
            "Tutorial geschafft. 5 Zombies in 1 Minute 42. 23 Schüsse, 14 Treffer, davon 3"
                + " Kopfschüsse. Tippe, um das Hauptmenü zu öffnen.");
  }

  @Test
  void lists_each_figure_of_the_round_as_a_separate_phrase() {
    assertThat(
            SpokenStatistics.of(
                    statisticsWith(Kills.none().plus(EnemyKind.ZOMBIE, 2).plus(EnemyKind.DOG, 5)),
                    true,
                    Mood.SCARY,
                    new PlayedLevel.Arcade(),
                    ControlScheme.TOUCH)
                .phrases())
        .containsExactly(
            "Du bist tot.",
            "Neuer Highscore!",
            "5 Hunde",
            "und 2 Zombies",
            "in 3 Minuten 12.",
            "40 Schüsse,",
            "30 Treffer,",
            "davon 4 Kopfschüsse.",
            "Tippe, um das Hauptmenü zu öffnen.");
  }

  @Test
  void says_seconds_only_under_a_minute() {
    assertThat(
            SpokenStatistics.of(
                    new RoundStatistics(
                        RoundEnding.CLEARED,
                        Kills.none().plus(EnemyKind.ZOMBIE, 5),
                        new Milliseconds(42_400),
                        5,
                        5,
                        5),
                    false,
                    Mood.SCARY,
                    new PlayedLevel.Arcade(),
                    ControlScheme.TOUCH)
                .text())
        .contains("5 Zombies in 42 Sekunden.");
  }

  @Test
  void says_whole_minutes_without_seconds() {
    assertThat(
            SpokenStatistics.of(
                    new RoundStatistics(
                        RoundEnding.CLEARED,
                        Kills.none().plus(EnemyKind.ZOMBIE, 5),
                        new Milliseconds(120_200),
                        5,
                        5,
                        5),
                    false,
                    Mood.SCARY,
                    new PlayedLevel.Arcade(),
                    ControlScheme.TOUCH)
                .text())
        .contains("in 2 Minuten.");
  }

  @Test
  void uses_singular_for_one() {
    assertThat(
            SpokenStatistics.of(
                    new RoundStatistics(
                        RoundEnding.CLEARED,
                        Kills.none().plus(EnemyKind.ZOMBIE, 1),
                        new Milliseconds(61_000),
                        1,
                        1,
                        1),
                    false,
                    Mood.SCARY,
                    new PlayedLevel.Arcade(),
                    ControlScheme.TOUCH)
                .text())
        .contains("1 Zombie in 1 Minute 1. 1 Schuss, 1 Treffer, davon 1 Kopfschuss.");
  }

  @Test
  void opens_with_death_when_the_player_was_killed() {
    assertThat(
            SpokenStatistics.of(
                    new RoundStatistics(
                        RoundEnding.PLAYER_KILLED,
                        Kills.none().plus(EnemyKind.ZOMBIE, 7),
                        new Milliseconds(192_000),
                        40,
                        30,
                        4),
                    false,
                    Mood.SCARY,
                    new PlayedLevel.Arcade(),
                    ControlScheme.TOUCH)
                .text())
        .isEqualTo(
            "Du bist tot. 7 Zombies in 3 Minuten 12. 40 Schüsse, 30 Treffer, davon 4"
                + " Kopfschüsse. Tippe, um das Hauptmenü zu öffnen.");
  }

  @Test
  void announces_a_new_highscore_after_the_opening() {
    assertThat(
            SpokenStatistics.of(
                    new RoundStatistics(
                        RoundEnding.PLAYER_KILLED,
                        Kills.none().plus(EnemyKind.ZOMBIE, 23),
                        new Milliseconds(252_000),
                        80,
                        60,
                        9),
                    true,
                    Mood.SCARY,
                    new PlayedLevel.Arcade(),
                    ControlScheme.TOUCH)
                .text())
        .isEqualTo(
            "Du bist tot. Neuer Highscore! 23 Zombies in 4 Minuten 12. 80 Schüsse, 60 Treffer,"
                + " davon 9 Kopfschüsse. Tippe, um das Hauptmenü zu öffnen.");
  }

  @Test
  void the_cute_mood_counts_unicorns_and_heart_hits_and_cuddles_the_player() {
    assertThat(
            SpokenStatistics.of(
                    new RoundStatistics(
                        RoundEnding.PLAYER_KILLED,
                        Kills.none().plus(EnemyKind.ZOMBIE, 7),
                        new Milliseconds(192_000),
                        40,
                        30,
                        4),
                    false,
                    Mood.CUTE,
                    new PlayedLevel.Arcade(),
                    ControlScheme.TOUCH)
                .text())
        .isEqualTo(
            "Du bist verknuddelt. 7 Einhörner in 3 Minuten 12. 40 Schüsse, 30 Treffer, davon 4"
                + " Herztreffer. Tippe, um das Hauptmenü zu öffnen.");
  }

  @Test
  void the_cute_mood_uses_singular_for_one_unicorn() {
    assertThat(
            SpokenStatistics.of(
                    new RoundStatistics(
                        RoundEnding.CLEARED,
                        Kills.none().plus(EnemyKind.ZOMBIE, 1),
                        new Milliseconds(61_000),
                        1,
                        1,
                        1),
                    false,
                    Mood.CUTE,
                    new PlayedLevel.Arcade(),
                    ControlScheme.TOUCH)
                .text())
        .contains("1 Einhorn in 1 Minute 1. 1 Schuss, 1 Treffer, davon 1 Herztreffer.");
  }

  @Test
  void counts_each_kind_of_enemy_with_the_most_killed_first() {
    assertThat(spokenScaryKills(Kills.none().plus(EnemyKind.ZOMBIE, 2).plus(EnemyKind.DOG, 5)))
        .contains("Du bist tot. 5 Hunde und 2 Zombies in 3 Minuten 12.");
  }

  @Test
  void lists_zombies_before_dogs_when_as_many_fell() {
    assertThat(spokenScaryKills(Kills.none().plus(EnemyKind.DOG, 1).plus(EnemyKind.ZOMBIE, 1)))
        .contains("Du bist tot. 1 Zombie und 1 Hund in 3 Minuten 12.");
  }

  @Test
  void mentions_only_the_kinds_that_fell() {
    assertThat(spokenScaryKills(Kills.none().plus(EnemyKind.ZOMBIE, 2)))
        .contains("Du bist tot. 2 Zombies in 3 Minuten 12.");
  }

  @Test
  void says_no_enemies_without_kills() {
    assertThat(spokenScaryKills(Kills.none()))
        .contains("Du bist tot. Keine Gegner in 3 Minuten 12.");
  }

  @Test
  void the_cute_mood_counts_puppies_and_unicorns() {
    assertThat(
            SpokenStatistics.of(
                    statisticsWith(Kills.none().plus(EnemyKind.ZOMBIE, 2).plus(EnemyKind.DOG, 5)),
                    false,
                    Mood.CUTE,
                    new PlayedLevel.Arcade(),
                    ControlScheme.TOUCH)
                .text())
        .contains("Du bist verknuddelt. 5 Welpen und 2 Einhörner in 3 Minuten 12.");
  }

  private static String spokenScaryKills(Kills kills) {
    return SpokenStatistics.of(
            statisticsWith(kills), false, Mood.SCARY, new PlayedLevel.Arcade(), ControlScheme.TOUCH)
        .text();
  }

  private static RoundStatistics statisticsWith(Kills kills) {
    return new RoundStatistics(
        RoundEnding.PLAYER_KILLED, kills, new Milliseconds(192_000), 40, 30, 4);
  }

  @Test
  void sums_up_level_one_and_invites_to_level_two() {
    assertThat(
            SpokenStatistics.of(
                    exitReachedAfterEightySeconds(),
                    false,
                    Mood.SCARY,
                    new PlayedLevel.Story(StoryLevel.ONE),
                    ControlScheme.TOUCH)
                .text())
        .isEqualTo(
            "Level 1 geschafft. 1 Zombie in 1 Minute 20. 9 Schüsse, 5 Treffer, davon 1"
                + " Kopfschuss. Tippe, um Level 2 zu starten.");
  }

  @Test
  void sums_up_level_two_and_invites_to_the_main_menu() {
    assertThat(
            SpokenStatistics.of(
                    exitReachedAfterEightySeconds(),
                    false,
                    Mood.SCARY,
                    new PlayedLevel.Story(StoryLevel.TWO),
                    ControlScheme.TOUCH)
                .text())
        .isEqualTo(
            "Level 2 geschafft. 1 Zombie in 1 Minute 20. 9 Schüsse, 5 Treffer, davon 1"
                + " Kopfschuss. Tippe, um das Hauptmenü zu öffnen.");
  }

  @Test
  void a_death_in_level_one_still_invites_to_the_main_menu() {
    assertThat(
            SpokenStatistics.of(
                    statisticsWith(Kills.none()),
                    false,
                    Mood.SCARY,
                    new PlayedLevel.Story(StoryLevel.ONE),
                    ControlScheme.TOUCH)
                .text())
        .startsWith("Du bist tot. ")
        .endsWith("Tippe, um das Hauptmenü zu öffnen.");
  }

  private static RoundStatistics exitReachedAfterEightySeconds() {
    return new RoundStatistics(
        RoundEnding.EXIT_REACHED,
        Kills.none().plus(EnemyKind.ZOMBIE, 1),
        new Milliseconds(80_000),
        9,
        5,
        1);
  }

  @Test
  void a_random_level_reached_tells_how_many_of_all_zombies_fell() {
    assertThat(
            SpokenStatistics.of(
                    exitReachedAfterEightySeconds(),
                    false,
                    Mood.SCARY,
                    LevelBriefingTest.randomLevel(3, new ZombieCount.Rolled()),
                    ControlScheme.TOUCH)
                .text())
        .isEqualTo(
            "Fahrstuhl erreicht. 1 von 3 Zombies in 1 Minute 20. 9 Schüsse, 5 Treffer, davon 1"
                + " Kopfschuss. Tippe, um zum Zufallsmodus zurückzukehren.");
  }

  @Test
  void a_death_in_a_random_level_counts_unicorns_of_a_single_one() {
    assertThat(
            SpokenStatistics.of(
                    statisticsWith(Kills.none()),
                    false,
                    Mood.CUTE,
                    LevelBriefingTest.randomLevel(1, new ZombieCount.Exact(1)),
                    ControlScheme.TOUCH)
                .text())
        .startsWith("Du bist verknuddelt. 0 von 1 Einhorn in ")
        .endsWith("Tippe, um zum Zufallsmodus zurückzukehren.");
  }

  private static final RandomRanking RANKED_WITH_ZOMBIES =
      new RandomRanking(new Share(0.95), new Share(0.6875), Optional.of(new Share(1.0)));
  private static final RandomRanking RANKED_WITHOUT_ZOMBIES =
      new RandomRanking(new Share(1.0), new Share(0.82), Optional.empty());

  @Test
  void a_random_level_reached_announces_the_ranks_and_the_exploration() {
    assertThat(
            SpokenStatistics.of(
                    exitReachedWith(Kills.none().plus(EnemyKind.ZOMBIE, 2), 192_000),
                    false,
                    Mood.SCARY,
                    LevelBriefingTest.randomLevel(3, new ZombieCount.Exact(3)),
                    ControlScheme.TOUCH,
                    Optional.of(RANKED_WITH_ZOMBIES))
                .text())
        .isEqualTo(
            "Fahrstuhl erreicht. Rang A. Zeit S, Erkundung B, Zombies S. 2 von 3 Zombies in"
                + " 3 Minuten 12. 68 Prozent erkundet. 10 Schüsse, 8 Treffer, davon 2"
                + " Kopfschüsse. Tippe, um zum Zufallsmodus zurückzukehren.");
  }

  @Test
  void the_cute_mood_ranks_the_unicorns_and_counts_heart_hits() {
    assertThat(
            SpokenStatistics.of(
                    exitReachedWith(Kills.none().plus(EnemyKind.ZOMBIE, 2), 192_000),
                    false,
                    Mood.CUTE,
                    LevelBriefingTest.randomLevel(3, new ZombieCount.Exact(3)),
                    ControlScheme.TOUCH,
                    Optional.of(RANKED_WITH_ZOMBIES))
                .text())
        .contains("Zeit S, Erkundung B, Einhörner S. 2 von 3 Einhörner in")
        .contains("davon 2 Herztreffer.");
  }

  @Test
  void a_random_level_without_zombies_leaves_out_the_zombie_rank() {
    assertThat(
            SpokenStatistics.of(
                    exitReachedWith(Kills.none(), 160_000),
                    false,
                    Mood.SCARY,
                    LevelBriefingTest.randomLevel(0, new ZombieCount.Exact(0)),
                    ControlScheme.TOUCH,
                    Optional.of(RANKED_WITHOUT_ZOMBIES))
                .text())
        .isEqualTo(
            "Fahrstuhl erreicht. Rang S. Zeit S, Erkundung A. 0 von 0 Zombies in 2 Minuten 40."
                + " 82 Prozent erkundet. 0 Schüsse, 0 Treffer, davon 0 Kopfschüsse. Tippe, um"
                + " zum Zufallsmodus zurückzukehren.");
  }

  @Test
  void a_ranked_random_level_on_the_pc_asks_to_press_enter() {
    assertThat(
            SpokenStatistics.of(
                    exitReachedWith(Kills.none(), 160_000),
                    false,
                    Mood.SCARY,
                    LevelBriefingTest.randomLevel(0, new ZombieCount.Exact(0)),
                    ControlScheme.KEYBOARD,
                    Optional.of(RANKED_WITHOUT_ZOMBIES))
                .text())
        .startsWith("Fahrstuhl erreicht. Rang S.")
        .endsWith("Drücke Enter, um zum Zufallsmodus zurückzukehren.");
  }

  @Test
  void a_death_in_a_random_level_names_no_rank() {
    assertThat(
            SpokenStatistics.of(
                    statisticsWith(Kills.none()),
                    false,
                    Mood.SCARY,
                    LevelBriefingTest.randomLevel(3, new ZombieCount.Exact(3)),
                    ControlScheme.TOUCH,
                    Optional.empty())
                .text())
        .isEqualTo(
            "Du bist tot. 0 von 3 Zombies in 3 Minuten 12. 40 Schüsse, 30 Treffer, davon 4"
                + " Kopfschüsse. Tippe, um zum Zufallsmodus zurückzukehren.");
  }

  private static RoundStatistics exitReachedWith(Kills kills, long millis) {
    int hits = kills.total() == 0 ? 0 : 8;
    return new RoundStatistics(
        RoundEnding.EXIT_REACHED,
        kills,
        new Milliseconds(millis),
        kills.total() == 0 ? 0 : 10,
        hits,
        kills.total() == 0 ? 0 : 2);
  }
}
