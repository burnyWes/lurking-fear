package lurkingfear.game.domain;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public record SpawnSchedule(
    Optional<Opening> opening,
    List<SpawnStage> stages,
    Milliseconds shortestPause,
    Milliseconds longestPause,
    double dogShare) {

  private static final long MILLIS_PER_MINUTE = 60_000;
  private static final double NO_DOGS = 0;
  private static final double ONLY_DOGS = 1;
  private static final int DOGS_HOLDING_BACK_ZOMBIES = 2;
  private static final Opening ARCADE_OPENING = new Opening(1, minutes(2));
  private static final List<SpawnStage> ARCADE_STAGES =
      List.of(
          new SpawnStage(Optional.of(minutes(2)), 2, 0),
          new SpawnStage(Optional.of(minutes(3)), 3, 1),
          new SpawnStage(Optional.of(minutes(4)), 4, 1),
          new SpawnStage(Optional.of(minutes(6)), 4, 2),
          new SpawnStage(Optional.of(minutes(8)), 6, 2),
          new SpawnStage(Optional.empty(), 6, 3));
  private static final Milliseconds ARCADE_SHORTEST_PAUSE = new Milliseconds(5000);
  private static final Milliseconds ARCADE_LONGEST_PAUSE = new Milliseconds(20_000);
  private static final double ARCADE_DOG_SHARE = 0.25;

  public SpawnSchedule {
    stages = List.copyOf(stages);
    if (stages.isEmpty()) {
      throw new IllegalArgumentException("a schedule needs at least one stage");
    }
    if (stages.get(stages.size() - 1).until().isPresent()) {
      throw new IllegalArgumentException("the last stage must last until the round ends");
    }
    for (int index = 1; index < stages.size(); index++) {
      Optional<Milliseconds> previousEnd = stages.get(index - 1).until();
      Optional<Milliseconds> end = stages.get(index).until();
      if (previousEnd.isEmpty()) {
        throw new IllegalArgumentException("only the last stage may last until the round ends");
      }
      if (end.filter(later -> !previousEnd.get().isShorterThan(later)).isPresent()) {
        throw new IllegalArgumentException("stages must end one after another");
      }
    }
    if (!shortestPause.isAtMost(longestPause)) {
      throw new IllegalArgumentException("the shortest spawn pause must not exceed the longest");
    }
    if (dogShare < NO_DOGS || dogShare > ONLY_DOGS) {
      throw new IllegalArgumentException("the dog share must lie between zero and one");
    }
  }

  public static SpawnSchedule only(
      EnemyKind kind, int places, Milliseconds shortestPause, Milliseconds longestPause) {
    boolean dogs = kind == EnemyKind.DOG;
    return new SpawnSchedule(
        Optional.empty(),
        List.of(new SpawnStage(Optional.empty(), places, dogs ? places : 0)),
        shortestPause,
        longestPause,
        dogs ? ONLY_DOGS : NO_DOGS);
  }

  public static SpawnSchedule arcade() {
    return new SpawnSchedule(
        Optional.of(ARCADE_OPENING),
        ARCADE_STAGES,
        ARCADE_SHORTEST_PAUSE,
        ARCADE_LONGEST_PAUSE,
        ARCADE_DOG_SHARE);
  }

  public boolean hasRoomBeside(Headcount inPlay, Milliseconds playTime, Kills kills) {
    return !kindsWelcome(inPlay, playTime, kills).isEmpty();
  }

  public Optional<EnemyKind> nextKind(
      Headcount inPlay, Milliseconds playTime, Kills kills, Randomness randomness) {
    List<EnemyKind> welcome = kindsWelcome(inPlay, playTime, kills);
    if (welcome.size() < EnemyKind.values().length) {
      return welcome.stream().findFirst();
    }
    return Optional.of(randomness.fraction() < dogShare ? EnemyKind.DOG : EnemyKind.ZOMBIE);
  }

  public Milliseconds pauseFrom(Randomness randomness) {
    return randomness.durationBetween(shortestPause, longestPause);
  }

  private List<EnemyKind> kindsWelcome(Headcount inPlay, Milliseconds playTime, Kills kills) {
    SpawnStage stage = stageAt(playTime, kills);
    List<EnemyKind> welcome = new ArrayList<>();
    if (!stage.hasRoomBeside(inPlay)) {
      return welcome;
    }
    if (zombiesMayJoin(inPlay)) {
      welcome.add(EnemyKind.ZOMBIE);
    }
    if (dogShare > NO_DOGS && stage.allowsAnotherDogBeside(inPlay)) {
      welcome.add(EnemyKind.DOG);
    }
    return welcome;
  }

  private boolean zombiesMayJoin(Headcount inPlay) {
    return dogShare < ONLY_DOGS && inPlay.dogs() < DOGS_HOLDING_BACK_ZOMBIES;
  }

  private SpawnStage stageAt(Milliseconds playTime, Kills kills) {
    Optional<Opening> openingInForce = opening.filter(start -> start.isInForceAt(playTime, kills));
    if (openingInForce.isPresent()) {
      return openingInForce.get().asStage();
    }
    return stages.stream().filter(stage -> stage.isInForceAt(playTime)).findFirst().orElseThrow();
  }

  private static Milliseconds minutes(long count) {
    return new Milliseconds(count * MILLIS_PER_MINUTE);
  }
}
