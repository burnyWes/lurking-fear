package lurkingfear.game.domain;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public record RandomRanking(
    Share time, Share exploration, Optional<Share> zombies, Optional<Share> dogs) {

  private static final long TARGET_MILLIS_PER_FLOOR_TILE = 1_000;
  private static final int TIMES_THE_TARGET_FOR_NOTHING = 3;

  public RandomRanking {
    Objects.requireNonNull(time);
    Objects.requireNonNull(exploration);
    Objects.requireNonNull(zombies);
    Objects.requireNonNull(dogs);
  }

  public RandomRanking(Share time, Share exploration, Optional<Share> zombies) {
    this(time, exploration, zombies, Optional.empty());
  }

  public static RandomRanking of(
      GeneratedLevel level, RoundStatistics statistics, Share exploration) {
    return new RandomRanking(
        timeShare(statistics.duration(), level.arena().floorTiles().size()),
        exploration,
        shareOf(EnemyKind.ZOMBIE, level.zombies().size(), statistics.kills()),
        shareOf(EnemyKind.DOG, level.dogs().size(), statistics.kills()));
  }

  private static Optional<Share> shareOf(EnemyKind kind, int inAll, Kills kills) {
    return inAll == 0 ? Optional.empty() : Optional.of(Share.of(kills.countOf(kind), inAll));
  }

  public static Share timeShare(Milliseconds duration, int floorTiles) {
    double target = (double) floorTiles * TARGET_MILLIS_PER_FLOOR_TILE;
    double overTarget = duration.value() - target;
    if (overTarget <= 0) {
      return new Share(1);
    }
    double fallingSpan = target * (TIMES_THE_TARGET_FOR_NOTHING - 1);
    return new Share(Math.max(0, 1 - overTarget / fallingSpan));
  }

  public Rank overall() {
    List<Share> shares = new ArrayList<>(List.of(time, exploration));
    zombies.ifPresent(shares::add);
    dogs.ifPresent(shares::add);
    return Rank.of(Share.average(shares));
  }

  public Rank timeRank() {
    return Rank.of(time);
  }

  public Rank explorationRank() {
    return Rank.of(exploration);
  }

  public Optional<Rank> zombieRank() {
    return zombies.map(Rank::of);
  }

  public Optional<Rank> dogRank() {
    return dogs.map(Rank::of);
  }
}
