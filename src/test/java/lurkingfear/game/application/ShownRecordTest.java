package lurkingfear.game.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.atIndex;

import java.util.List;
import lurkingfear.game.domain.CalendarDate;
import lurkingfear.game.domain.EnemyKind;
import lurkingfear.game.domain.Highscore;
import lurkingfear.game.domain.Kills;
import lurkingfear.game.domain.Milliseconds;
import lurkingfear.game.domain.Mood;
import lurkingfear.game.domain.RecordRow;
import lurkingfear.game.domain.RoundEnding;
import lurkingfear.game.domain.RoundStatistics;
import lurkingfear.game.domain.StoryLevel;
import lurkingfear.game.domain.ZombieCount;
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
                round, Mood.SCARY, LevelBriefingTest.randomLevel(3, new ZombieCount.Exact(3))))
        .containsExactly(
            new RecordRow("Zombies", "2 von 3"),
            new RecordRow("Dauer", "1:05"),
            new RecordRow("Schüsse", "7"),
            new RecordRow("Treffer", "4"),
            new RecordRow("Kopfschüsse", "1"));
  }

  @Test
  void a_random_level_reached_heads_its_result_with_the_lift() {
    PlayedLevel random = LevelBriefingTest.randomLevel(0, new ZombieCount.Exact(0));

    assertThat(ShownResult.headingOf(RoundEnding.EXIT_REACHED, random))
        .isEqualTo("Fahrstuhl erreicht");
    assertThat(ShownResult.headingOf(RoundEnding.PLAYER_KILLED, random)).isEqualTo("Game over");
    assertThat(
            ShownResult.headingOf(RoundEnding.EXIT_REACHED, new PlayedLevel.Story(StoryLevel.ONE)))
        .isEqualTo("Level geschafft");
  }
}
