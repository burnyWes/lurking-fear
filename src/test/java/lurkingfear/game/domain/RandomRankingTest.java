package lurkingfear.game.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;

class RandomRankingTest {

  private static final int TARGET_SECONDS = 180;

  @Test
  void up_to_one_second_per_floor_tile_the_time_counts_fully() {
    assertThat(timeShareAfter(0)).isEqualTo(1.0);
    assertThat(timeShareAfter(180)).isEqualTo(1.0);
  }

  @Test
  void beyond_the_target_the_time_falls_evenly_to_nothing_at_three_times_the_target() {
    assertThat(timeShareAfter(216)).isCloseTo(0.9, within(0.0001));
    assertThat(timeShareAfter(270)).isCloseTo(0.75, within(0.0001));
    assertThat(timeShareAfter(324)).isCloseTo(0.6, within(0.0001));
    assertThat(timeShareAfter(396)).isCloseTo(0.4, within(0.0001));
    assertThat(timeShareAfter(540)).isEqualTo(0.0);
    assertThat(timeShareAfter(900)).isEqualTo(0.0);
  }

  @Test
  void the_zombie_share_counts_the_fallen_out_of_all_zombies_in_the_level() {
    GeneratedLevel level = corridorWithZombies(4);

    RandomRanking ranking = RandomRanking.of(level, exitReachedAfter(2, 4_000), new Share(0.5));

    assertThat(ranking.zombies()).contains(new Share(0.5));
    assertThat(ranking.exploration()).isEqualTo(new Share(0.5));
    assertThat(ranking.time()).isEqualTo(new Share(1.0));
  }

  @Test
  void the_target_time_follows_the_floor_tiles_of_the_generated_level() {
    GeneratedLevel level = corridorWithZombies(0);
    int floorTiles = level.arena().floorTiles().size();

    RandomRanking ranking =
        RandomRanking.of(level, exitReachedAfter(0, floorTiles * 2_000L), new Share(1.0));

    assertThat(ranking.time().value()).isCloseTo(0.5, within(0.0001));
  }

  @Test
  void without_zombies_there_is_no_zombie_share_and_the_overall_rank_ignores_it() {
    RandomRanking ranking =
        RandomRanking.of(corridorWithZombies(0), exitReachedAfter(0, 1_000), new Share(0.8));

    assertThat(ranking.zombies()).isEmpty();
    assertThat(ranking.zombieRank()).isEmpty();
    assertThat(ranking.overall()).isEqualTo(Rank.S);
  }

  @Test
  void the_overall_rank_rates_the_average_of_all_shares() {
    RandomRanking ranking =
        new RandomRanking(new Share(0.76), new Share(0.61), Optional.of(new Share(1.0)));

    assertThat(ranking.timeRank()).isEqualTo(Rank.A);
    assertThat(ranking.explorationRank()).isEqualTo(Rank.B);
    assertThat(ranking.zombieRank()).contains(Rank.S);
    assertThat(ranking.overall()).isEqualTo(Rank.A);
  }

  @Test
  void a_generated_maze_is_ranked_by_its_own_size() {
    GeneratedLevel level = MazeGenerator.generate(LevelSize.SMALL, 3, new SeededRandomness(1));

    RandomRanking ranking = RandomRanking.of(level, exitReachedAfter(3, 1_000), new Share(0.2));

    assertThat(ranking.zombieRank()).contains(Rank.S);
    assertThat(ranking.explorationRank()).isEqualTo(Rank.D);
  }

  @Test
  void the_dog_share_counts_the_fallen_out_of_all_dogs_in_the_level() {
    GeneratedLevel level = corridorWith(2, 4);
    RoundStatistics statistics =
        new RoundStatistics(
            RoundEnding.EXIT_REACHED,
            Kills.none().plus(EnemyKind.ZOMBIE, 2).plus(EnemyKind.DOG, 1),
            new Milliseconds(1_000),
            0,
            0,
            0);

    RandomRanking ranking = RandomRanking.of(level, statistics, new Share(1.0));

    assertThat(ranking.dogs()).contains(new Share(0.25));
    assertThat(ranking.dogRank()).contains(Rank.D);
  }

  @Test
  void without_dogs_there_is_no_dog_share() {
    RandomRanking ranking =
        RandomRanking.of(corridorWithZombies(2), exitReachedAfter(2, 1_000), new Share(1.0));

    assertThat(ranking.dogs()).isEmpty();
    assertThat(ranking.dogRank()).isEmpty();
  }

  @Test
  void the_overall_rank_averages_the_dogs_in_as_well() {
    RandomRanking ranking =
        new RandomRanking(
            new Share(1.0), new Share(1.0), Optional.of(new Share(1.0)), Optional.of(new Share(0)));

    assertThat(ranking.overall()).isEqualTo(Rank.of(new Share(0.75)));
  }

  @Test
  void the_overall_rank_averages_the_dogs_without_zombies() {
    RandomRanking ranking =
        new RandomRanking(
            new Share(1.0), new Share(1.0), Optional.empty(), Optional.of(new Share(0.1)));

    assertThat(ranking.overall()).isEqualTo(Rank.of(new Share(0.7)));
  }

  private static double timeShareAfter(long seconds) {
    return RandomRanking.timeShare(new Milliseconds(seconds * 1_000), TARGET_SECONDS).value();
  }

  private static RoundStatistics exitReachedAfter(int zombiesKilled, long millis) {
    return new RoundStatistics(
        RoundEnding.EXIT_REACHED,
        Kills.none().plus(EnemyKind.ZOMBIE, zombiesKilled),
        new Milliseconds(millis),
        0,
        0,
        0);
  }

  private static GeneratedLevel corridorWithZombies(int zombies) {
    int length = zombies + 2;
    Set<Tile> floor =
        IntStream.range(0, length)
            .mapToObj(column -> new Tile(column, 0))
            .collect(Collectors.toSet());
    List<Tile> zombieTiles =
        IntStream.rangeClosed(1, zombies).mapToObj(column -> new Tile(column, 0)).toList();
    return new GeneratedLevel(
        Arena.withFloor(floor), new Tile(0, 0), new Tile(length - 1, 0), zombieTiles, List.of());
  }

  private static GeneratedLevel corridorWith(int zombies, int dogs) {
    int length = zombies + dogs + 2;
    Set<Tile> floor =
        IntStream.range(0, length)
            .mapToObj(column -> new Tile(column, 0))
            .collect(Collectors.toSet());
    List<Tile> zombieTiles =
        IntStream.rangeClosed(1, zombies).mapToObj(column -> new Tile(column, 0)).toList();
    List<Tile> dogTiles =
        IntStream.rangeClosed(zombies + 1, zombies + dogs)
            .mapToObj(column -> new Tile(column, 0))
            .toList();
    return new GeneratedLevel(
        Arena.withFloor(floor),
        new Tile(0, 0),
        new Tile(length - 1, 0),
        zombieTiles,
        dogTiles,
        List.of());
  }
}
