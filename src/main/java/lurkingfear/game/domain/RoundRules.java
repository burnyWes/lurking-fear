package lurkingfear.game.domain;

import java.util.Optional;

public record RoundRules(
    Arena arena,
    Position player,
    Position zombieSpawn,
    ZombieKind zombieKind,
    Milliseconds shortestRespawn,
    Milliseconds longestRespawn,
    Optional<Integer> killsToClear) {

  private static final Milliseconds TUTORIAL_RESPAWN = new Milliseconds(5000);
  private static final int TUTORIAL_KILLS_TO_CLEAR = 5;
  private static final Milliseconds ARCADE_SHORTEST_RESPAWN = new Milliseconds(3000);
  private static final Milliseconds ARCADE_LONGEST_RESPAWN = new Milliseconds(6000);

  public RoundRules {
    if (!shortestRespawn.isAtMost(longestRespawn)) {
      throw new IllegalArgumentException("the shortest respawn must not exceed the longest");
    }
    if (killsToClear.filter(kills -> kills < 1).isPresent()) {
      throw new IllegalArgumentException("clearing a round needs at least one kill");
    }
  }

  public static RoundRules tutorial() {
    Arena arena = Arena.tutorial();
    return new RoundRules(
        arena,
        arena.centerOf(arena.bottomMiddle()),
        arena.centerOf(arena.topMiddle()),
        ZombieKind.tutorial(),
        TUTORIAL_RESPAWN,
        TUTORIAL_RESPAWN,
        Optional.of(TUTORIAL_KILLS_TO_CLEAR));
  }

  public static RoundRules arcade() {
    Arena arena = Arena.arcade();
    Position middle = arena.middle();
    return new RoundRules(
        arena,
        middle,
        arena.frontEdgeStraightAheadOf(middle),
        ZombieKind.arcade(),
        ARCADE_SHORTEST_RESPAWN,
        ARCADE_LONGEST_RESPAWN,
        Optional.empty());
  }

  public boolean isClearedAfter(int zombiesKilled) {
    return killsToClear.filter(kills -> zombiesKilled >= kills).isPresent();
  }
}
