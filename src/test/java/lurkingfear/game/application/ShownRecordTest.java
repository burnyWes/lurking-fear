package lurkingfear.game.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.atIndex;

import java.util.List;
import java.util.Optional;
import lurkingfear.game.domain.CalendarDate;
import lurkingfear.game.domain.EnemyCount;
import lurkingfear.game.domain.EnemyKind;
import lurkingfear.game.domain.Highscore;
import lurkingfear.game.domain.Kills;
import lurkingfear.game.domain.Milliseconds;
import lurkingfear.game.domain.Mood;
import lurkingfear.game.domain.RandomRanking;
import lurkingfear.game.domain.RecordRow;
import lurkingfear.game.domain.RoundEnding;
import lurkingfear.game.domain.RoundStatistics;
import lurkingfear.game.domain.Share;
import lurkingfear.game.domain.StoryLevel;
import org.junit.jupiter.api.Test;

class ShownRecordTest {

  private static final CalendarDate CHRISTMAS_EVE = new CalendarDate(24, 12, 2026);

  @Test
  void shows_the_record_with_the_total_and_one_row_per_enemy_kind() {
    assertThat(ShownRecord.rowsOf(recordLasting(204_000, CHRISTMAS_EVE), Mood.SCARY))
        .containsExactly(
            new RecordRow("Gegner", "12"),
            new RecordRow("Zombies", "12"),
            new RecordRow("Dauer", "3:24"),
            new RecordRow("Schüsse", "31"),
            new RecordRow("Treffer", "20"),
            new RecordRow("Kopfschüsse", "4"),
            new RecordRow("Datum", "24.12.2026"));
  }

  @Test
  void shows_a_finished_round_like_the_record_without_a_date() {
    RoundStatistics round = recordLasting(204_000, CHRISTMAS_EVE).round();

    assertThat(ShownRecord.rowsOf(round, Mood.SCARY))
        .containsExactly(
            new RecordRow("Gegner", "12"),
            new RecordRow("Zombies", "12"),
            new RecordRow("Dauer", "3:24"),
            new RecordRow("Schüsse", "31"),
            new RecordRow("Treffer", "20"),
            new RecordRow("Kopfschüsse", "4"));
  }

  @Test
  void names_the_enemies_and_headshots_by_mood() {
    List<RecordRow> rows = ShownRecord.rowsOf(recordLasting(204_000, CHRISTMAS_EVE), Mood.CUTE);

    assertThat(rows)
        .extracting(RecordRow::label)
        .containsExactly(
            "Gegner", "Einhörner", "Dauer", "Schüsse", "Treffer", "Herztreffer", "Datum");
  }

  @Test
  void lists_the_most_killed_kind_first_below_the_total() {
    Kills kills = Kills.none().plus(EnemyKind.ZOMBIE, 2).plus(EnemyKind.DOG, 5);

    assertThat(ShownRecord.rowsOf(recordWith(kills), Mood.SCARY))
        .startsWith(
            new RecordRow("Gegner", "7"),
            new RecordRow("Hunde", "5"),
            new RecordRow("Zombies", "2"))
        .contains(new RecordRow("Dauer", "3:24"), atIndex(3));
  }

  @Test
  void names_the_dogs_puppies_when_cute() {
    Kills kills = Kills.none().plus(EnemyKind.DOG, 5);

    assertThat(ShownRecord.rowsOf(recordWith(kills), Mood.CUTE))
        .startsWith(new RecordRow("Gegner", "5"), new RecordRow("Welpen", "5"));
  }

  @Test
  void shows_only_the_total_without_kills() {
    assertThat(ShownRecord.rowsOf(recordWith(Kills.none()), Mood.SCARY))
        .startsWith(new RecordRow("Gegner", "0"), new RecordRow("Dauer", "3:24"));
  }

  @Test
  void shows_the_duration_as_minutes_and_seconds() {
    assertThat(durationShownFor(204_000)).isEqualTo("3:24");
    assertThat(durationShownFor(45_000)).isEqualTo("0:45");
    assertThat(durationShownFor(4_499)).isEqualTo("0:04");
    assertThat(durationShownFor(4_500)).isEqualTo("0:05");
  }

  @Test
  void shows_the_date_with_leading_zeros() {
    List<RecordRow> rows =
        ShownRecord.rowsOf(recordLasting(204_000, new CalendarDate(5, 1, 2027)), Mood.SCARY);

    assertThat(rows.getLast()).isEqualTo(new RecordRow("Datum", "05.01.2027"));
  }

  private static String durationShownFor(long millis) {
    return ShownRecord.rowsOf(recordLasting(millis, CHRISTMAS_EVE), Mood.SCARY).get(2).value();
  }

  private static Highscore recordWith(Kills kills) {
    return new Highscore(
        new RoundStatistics(RoundEnding.PLAYER_KILLED, kills, new Milliseconds(204_000), 31, 20, 4),
        CHRISTMAS_EVE);
  }

  private static Highscore recordLasting(long millis, CalendarDate achievedOn) {
    return new Highscore(
        new RoundStatistics(
            RoundEnding.PLAYER_KILLED,
            Kills.none().plus(EnemyKind.ZOMBIE, 12),
            new Milliseconds(millis),
            31,
            20,
            4),
        achievedOn);
  }

  @Test
  void the_result_is_headed_after_how_the_round_ended() {
    assertThat(ShownResult.headingOf(RoundEnding.CLEARED)).isEqualTo("Tutorial geschafft");
    assertThat(ShownResult.headingOf(RoundEnding.EXIT_REACHED)).isEqualTo("Level geschafft");
    assertThat(ShownResult.headingOf(RoundEnding.PLAYER_KILLED)).isEqualTo("Game over");
  }

  @Test
  void a_random_level_shows_how_many_of_all_zombies_fell() {
    RoundStatistics round =
        new RoundStatistics(
            RoundEnding.EXIT_REACHED,
            Kills.none().plus(EnemyKind.ZOMBIE, 2),
            new Milliseconds(65_000),
            7,
            4,
            1);

    assertThat(
            ShownRecord.rowsOf(
                round, Mood.SCARY, LevelBriefingTest.randomLevel(3, new EnemyCount.Exact(3))))
        .containsExactly(
            new RecordRow("Zombies", "2 von 3"),
            new RecordRow("Dauer", "1:05"),
            new RecordRow("Schüsse", "7"),
            new RecordRow("Treffer", "4"),
            new RecordRow("Kopfschüsse", "1"));
  }

  @Test
  void a_random_level_reached_heads_its_result_with_the_lift() {
    PlayedLevel random = LevelBriefingTest.randomLevel(0, new EnemyCount.Exact(0));

    assertThat(ShownResult.headingOf(RoundEnding.EXIT_REACHED, random))
        .isEqualTo("Fahrstuhl erreicht");
    assertThat(ShownResult.headingOf(RoundEnding.PLAYER_KILLED, random)).isEqualTo("Game over");
    assertThat(
            ShownResult.headingOf(
                RoundEnding.EXIT_REACHED,
                new PlayedLevel.Story(StoryLevel.ONE, StoryArrival.NEW_GAME)))
        .isEqualTo("Level geschafft");
  }

  @Test
  void a_story_level_shows_its_exploration_below_the_duration() {
    RoundStatistics round = recordLasting(204_000, CHRISTMAS_EVE).round();

    assertThat(
            ShownRecord.rowsOf(
                round,
                Mood.SCARY,
                new PlayedLevel.Story(StoryLevel.THREE, StoryArrival.REACHED),
                Optional.empty(),
                Optional.of(new Share(0.6875))))
        .containsExactly(
            new RecordRow("Gegner", "12"),
            new RecordRow("Zombies", "12"),
            new RecordRow("Dauer", "3:24"),
            new RecordRow("Erkundung", "68 %"),
            new RecordRow("Schüsse", "31"),
            new RecordRow("Treffer", "20"),
            new RecordRow("Kopfschüsse", "4"));
  }

  @Test
  void a_ranked_random_level_shows_each_rank_beside_its_figure() {
    assertThat(
            ShownRecord.rowsOf(
                rankedRound(Kills.none().plus(EnemyKind.ZOMBIE, 2)),
                Mood.SCARY,
                LevelBriefingTest.randomLevel(3, new EnemyCount.Exact(3)),
                Optional.of(
                    new RandomRanking(
                        new Share(0.95), new Share(0.6875), Optional.of(new Share(2.0 / 3))))))
        .containsExactly(
            new RecordRow("Zeit", "S, 3:12"),
            new RecordRow("Erkundung", "B, 68 %"),
            new RecordRow("Zombies", "B, 2 von 3"),
            new RecordRow("Schüsse", "10"),
            new RecordRow("Treffer", "8"),
            new RecordRow("Kopfschüsse", "2"));
  }

  @Test
  void a_ranked_random_level_without_zombies_shows_no_zombie_rank() {
    assertThat(
            ShownRecord.rowsOf(
                rankedRound(Kills.none()),
                Mood.CUTE,
                LevelBriefingTest.randomLevel(0, new EnemyCount.Exact(0)),
                Optional.of(new RandomRanking(new Share(1.0), new Share(0.896), Optional.empty()))))
        .contains(new RecordRow("Erkundung", "A, 89 %"), new RecordRow("Einhörner", "0 von 0"));
  }

  @Test
  void an_unranked_random_level_shows_the_duration_as_before() {
    PlayedLevel random = LevelBriefingTest.randomLevel(3, new EnemyCount.Exact(3));
    RoundStatistics round = rankedRound(Kills.none());

    assertThat(ShownRecord.rowsOf(round, Mood.SCARY, random, Optional.empty()))
        .isEqualTo(ShownRecord.rowsOf(round, Mood.SCARY, random));
  }

  @Test
  void a_ranked_random_level_with_dogs_shows_the_dog_rank_below_the_zombies() {
    assertThat(
            ShownRecord.rowsOf(
                rankedRound(Kills.none().plus(EnemyKind.ZOMBIE, 2).plus(EnemyKind.DOG, 1)),
                Mood.SCARY,
                LevelBriefingTest.randomLevel(
                    3, new EnemyCount.Exact(3), 2, new EnemyCount.Exact(2)),
                Optional.of(
                    new RandomRanking(
                        new Share(0.95),
                        new Share(0.6875),
                        Optional.of(new Share(1.0)),
                        Optional.of(new Share(0.5))))))
        .containsExactly(
            new RecordRow("Zeit", "S, 3:12"),
            new RecordRow("Erkundung", "B, 68 %"),
            new RecordRow("Zombies", "S, 2 von 3"),
            new RecordRow("Hunde", "C, 1 von 2"),
            new RecordRow("Schüsse", "10"),
            new RecordRow("Treffer", "8"),
            new RecordRow("Kopfschüsse", "2"));
  }

  @Test
  void a_death_in_a_random_level_with_dogs_shows_them_without_a_rank() {
    RoundStatistics round =
        new RoundStatistics(
            RoundEnding.PLAYER_KILLED,
            Kills.none().plus(EnemyKind.ZOMBIE, 1),
            new Milliseconds(125_000),
            7,
            4,
            1);

    assertThat(
            ShownRecord.rowsOf(
                round,
                Mood.SCARY,
                LevelBriefingTest.randomLevel(
                    3, new EnemyCount.Exact(3), 2, new EnemyCount.Exact(2)),
                Optional.empty()))
        .containsExactly(
            new RecordRow("Zombies", "1 von 3"),
            new RecordRow("Hunde", "0 von 2"),
            new RecordRow("Dauer", "2:05"),
            new RecordRow("Schüsse", "7"),
            new RecordRow("Treffer", "4"),
            new RecordRow("Kopfschüsse", "1"));
  }

  @Test
  void the_cute_mood_names_the_dog_row_puppies() {
    assertThat(
            ShownRecord.rowsOf(
                rankedRound(Kills.none()),
                Mood.CUTE,
                LevelBriefingTest.randomLevel(
                    1, new EnemyCount.Exact(1), 1, new EnemyCount.Exact(1))))
        .contains(new RecordRow("Welpen", "0 von 1"));
  }

  private static RoundStatistics rankedRound(Kills kills) {
    return new RoundStatistics(
        RoundEnding.EXIT_REACHED, kills, new Milliseconds(192_000), 10, 8, 2);
  }

  @Test
  void the_overall_rank_is_highlighted_apart_from_the_rows() {
    RandomRanking ranking = new RandomRanking(new Share(1.0), new Share(0.896), Optional.empty());

    assertThat(ShownRecord.highlightOf(Optional.of(ranking))).contains(new RecordRow("Rang", "S"));
    assertThat(ShownRecord.highlightOf(Optional.empty())).isEmpty();
  }
}
