package lurkingfear.game.application;

import java.util.Objects;
import java.util.Optional;
import lurkingfear.game.domain.CompassDirection;
import lurkingfear.game.domain.GeneratedLevel;
import lurkingfear.game.domain.Loadout;
import lurkingfear.game.domain.Moment;
import lurkingfear.game.domain.Music;
import lurkingfear.game.domain.RandomRanking;
import lurkingfear.game.domain.RandomSetup;
import lurkingfear.game.domain.Randomness;
import lurkingfear.game.domain.Round;
import lurkingfear.game.domain.RoundEnding;
import lurkingfear.game.domain.RoundStatistics;
import lurkingfear.game.domain.Share;
import lurkingfear.game.domain.StoryLevel;

sealed interface PlayedLevel {

  default Round startAt(Moment now, Randomness randomness, Loadout loadout) {
    return switch (this) {
      case Tutorial tutorial -> Round.tutorial(now, randomness);
      case Arcade arcade -> Round.arcade(now, randomness);
      case Story story -> Round.story(story.level(), now, randomness, loadout);
      case Random random -> Round.random(random.level(), now, randomness);
    };
  }

  default CompassDirection startFacing() {
    return this instanceof Story story ? story.level().startFacing() : CompassDirection.NORTH;
  }

  default Music music() {
    return this instanceof Tutorial ? Music.TUTORIAL : Music.ARCADE;
  }

  default boolean hasMap() {
    return !(this instanceof Arcade);
  }

  default boolean countsForTheHighscore() {
    return this instanceof Arcade;
  }

  default Optional<RandomRanking> rankingOf(RoundStatistics statistics, Share exploration) {
    return this instanceof Random random && statistics.ending() == RoundEnding.EXIT_REACHED
        ? Optional.of(RandomRanking.of(random.level(), statistics, exploration))
        : Optional.empty();
  }

  default Optional<Share> shownExplorationOf(Share exploration) {
    return this instanceof Story ? Optional.of(exploration) : Optional.empty();
  }

  record Tutorial() implements PlayedLevel {}

  record Arcade() implements PlayedLevel {}

  record Story(StoryLevel level, StoryArrival arrival) implements PlayedLevel {

    public Story {
      Objects.requireNonNull(level);
      Objects.requireNonNull(arrival);
    }
  }

  record Random(GeneratedLevel level, RandomSetup setup) implements PlayedLevel {

    public Random {
      Objects.requireNonNull(level);
      Objects.requireNonNull(setup);
    }

    int zombiesInAll() {
      return level.zombies().size();
    }

    int dogsInAll() {
      return level.dogs().size();
    }
  }
}
