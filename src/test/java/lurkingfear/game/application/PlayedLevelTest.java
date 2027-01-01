package lurkingfear.game.application;

import static org.assertj.core.api.Assertions.assertThat;

import lurkingfear.game.domain.EnemyCount;
import lurkingfear.game.domain.EnemyKind;
import lurkingfear.game.domain.Kills;
import lurkingfear.game.domain.Milliseconds;
import lurkingfear.game.domain.RoundEnding;
import lurkingfear.game.domain.RoundStatistics;
import lurkingfear.game.domain.Share;
import lurkingfear.game.domain.StoryLevel;
import org.junit.jupiter.api.Test;

class PlayedLevelTest {

  private static final Share HALF_EXPLORED = new Share(0.5);

  @Test
  void a_random_level_is_ranked_once_the_lift_is_reached() {
    PlayedLevel random = LevelBriefingTest.randomLevel(3, new EnemyCount.Exact(3));

    assertThat(random.rankingOf(endedBy(RoundEnding.EXIT_REACHED), HALF_EXPLORED))
        .hasValueSatisfying(ranking -> {
          assertThat(ranking.exploration()).isEqualTo(HALF_EXPLORED);
          assertThat(ranking.zombies()).contains(Share.of(1, 3));
        });
  }

  @Test
  void a_random_level_with_dogs_ranks_the_dogs_too() {
    PlayedLevel random =
        LevelBriefingTest.randomLevel(3, new EnemyCount.Exact(3), 2, new EnemyCount.Exact(2));
    RoundStatistics reached =
        new RoundStatistics(
            RoundEnding.EXIT_REACHED,
            Kills.none().plus(EnemyKind.ZOMBIE, 3).plus(EnemyKind.DOG, 1),
            new Milliseconds(60_000),
            3,
            2,
            1);

    assertThat(random.rankingOf(reached, HALF_EXPLORED))
        .hasValueSatisfying(ranking -> {
          assertThat(ranking.zombies()).contains(Share.of(3, 3));
          assertThat(ranking.dogs()).contains(Share.of(1, 2));
        });
  }

  @Test
  void a_death_in_a_random_level_is_not_ranked() {
    PlayedLevel random = LevelBriefingTest.randomLevel(3, new EnemyCount.Exact(3));

    assertThat(random.rankingOf(endedBy(RoundEnding.PLAYER_KILLED), HALF_EXPLORED)).isEmpty();
  }

  @Test
  void only_a_story_level_shows_its_exploration() {
    assertThat(
            new PlayedLevel.Story(StoryLevel.ONE, StoryArrival.NEW_GAME)
                .shownExplorationOf(HALF_EXPLORED))
        .contains(HALF_EXPLORED);
    assertThat(
            LevelBriefingTest.randomLevel(3, new EnemyCount.Exact(3))
                .shownExplorationOf(HALF_EXPLORED))
        .isEmpty();
    assertThat(new PlayedLevel.Arcade().shownExplorationOf(HALF_EXPLORED)).isEmpty();
    assertThat(new PlayedLevel.Tutorial().shownExplorationOf(HALF_EXPLORED)).isEmpty();
  }

  @Test
  void the_other_modes_are_not_ranked() {
    RoundStatistics reached = endedBy(RoundEnding.EXIT_REACHED);

    assertThat(
            new PlayedLevel.Story(StoryLevel.ONE, StoryArrival.NEW_GAME)
                .rankingOf(reached, HALF_EXPLORED))
        .isEmpty();
    assertThat(new PlayedLevel.Arcade().rankingOf(reached, HALF_EXPLORED)).isEmpty();
    assertThat(new PlayedLevel.Tutorial().rankingOf(reached, HALF_EXPLORED)).isEmpty();
  }

  private static RoundStatistics endedBy(RoundEnding ending) {
    return new RoundStatistics(
        ending, Kills.none().plus(EnemyKind.ZOMBIE, 1), new Milliseconds(60_000), 3, 2, 1);
  }
}
