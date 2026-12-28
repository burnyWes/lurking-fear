package lurkingfear.game.domain;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public final class Zombie implements Enemy {

  private static final Distance BITE_REACH = new Distance(0.5);
  private static final Distance MEASURING_TOLERANCE = new Distance(1e-9);
  private static final Distance RECOIL = new Distance(3);
  private static final Milliseconds REST_AFTER_RECOIL = new Milliseconds(2000);
  private static final Milliseconds STAGGER = new Milliseconds(1000);
  private static final Milliseconds SHORTEST_STEP = new Milliseconds(800);
  private static final Milliseconds LONGEST_STEP = new Milliseconds(1200);
  private static final Milliseconds SHORTEST_MOAN_PAUSE = new Milliseconds(2000);
  private static final Milliseconds LONGEST_MOAN_PAUSE = new Milliseconds(5000);
  private static final Milliseconds MOAN_AFTER_RISING = new Milliseconds(1000);
  private static final Milliseconds REST_AFTER_RISING = new Milliseconds(2000);
  private static final double BODY_WIDTH_METERS = 0.6;
  private static final double HEAD_WIDTH_METERS = 0.14;
  private static final Silhouette FACING_ANY_VIEWER =
      Silhouette.centered(BODY_WIDTH_METERS, HEAD_WIDTH_METERS);

  private final Speed pace;
  private final Optional<ZombieRevival> revival;
  private Position position;
  private Moment lastMoved;
  private Moment restingUntil;
  private int lifePoints;
  private Moment nextMoan;
  private Moment nextStep;
  private Sound nextShuffle = Sound.ZOMBIE_SHUFFLE_1;
  private boolean awake;
  private int risings;
  private Optional<Moment> risesAt = Optional.empty();
  private int lifePointsAfterRising;
  private boolean riseHeard = true;

  private Zombie(Position position, ZombieKind kind, int lifePoints, Moment appeared) {
    this.position = position;
    this.pace = kind.pace();
    this.revival = kind.revival();
    this.lastMoved = appeared;
    this.restingUntil = appeared;
    this.lifePoints = lifePoints;
    this.nextMoan = appeared;
    this.nextStep = appeared;
  }

  public static Zombie appear(Position spot, ZombieKind kind, Moment now, Randomness randomness) {
    return new Zombie(spot, kind, kind.lifePoints(randomness), now);
  }

  @Override
  public EnemyKind kind() {
    return EnemyKind.ZOMBIE;
  }

  @Override
  public Position position() {
    return position;
  }

  @Override
  public Optional<Bite> hunt(Position prey, Arena arena, Moment now) {
    riseIfDue(now);
    if (isDown()) {
      return Optional.empty();
    }
    if (!awake) {
      awake = arena.canSee(position, prey);
      restUntilAtLeast(now);
      return Optional.empty();
    }
    if (isResting(now)) {
      return Optional.empty();
    }
    Distance walked = pace.over(now.since(lastMoved));
    lastMoved = now;
    Position waypoint = arena.nextWaypoint(position, prey);
    if (!waypoint.equals(prey)) {
      position = position.towards(waypoint, walked);
      return Optional.empty();
    }
    Distance leftToBite = distanceLeftToBite(prey);
    if (walked.meters() == 0 || walked.isShorterThan(leftToBite.reducedBy(MEASURING_TOLERANCE))) {
      position = position.towards(prey, walked);
      return Optional.empty();
    }
    position = position.towards(prey, leftToBite);
    return Optional.of(new Bite(position));
  }

  @Override
  public Stride shoveAwayFrom(Position prey, Arena arena, Moment now) {
    if (isDown()) {
      return Stride.standingAt(position);
    }
    restUntilAtLeast(now.plus(REST_AFTER_RECOIL));
    if (pace.isStationary()) {
      return Stride.standingAt(position);
    }
    Stride recoil = arena.shoved(prey, position, RECOIL);
    position = recoil.reached();
    return recoil;
  }

  @Override
  public void take(ShotOutcome outcome, Damage damage, Moment now, Randomness randomness) {
    riseIfDue(now);
    if (isDown()) {
      throw new IllegalStateException("a zombie lying on the ground cannot be shot");
    }
    switch (outcome) {
      case MISS -> {}
      case HIT -> lifePoints = Math.max(0, lifePoints - damage.lifePoints());
      case CRITICAL -> lifePoints = 0;
    }
    if (isDown()) {
      planRisingAfter(outcome, now, randomness);
    }
  }

  @Override
  public Distance knockbackFrom(WeaponKind weapon) {
    return weapon.knockback();
  }

  @Override
  public void stagger(Position landing, Moment now) {
    if (isDown()) {
      return;
    }
    moveUnlessStationary(landing);
    restUntilAtLeast(now.plus(STAGGER));
  }

  @Override
  public boolean isDead() {
    return isDown() && risesAt.isEmpty();
  }

  @Override
  public boolean isDown() {
    return lifePoints == 0;
  }

  @Override
  public Silhouette silhouetteSeenFrom(Position viewer) {
    return FACING_ANY_VIEWER;
  }

  @Override
  public Optional<Sound> painSound() {
    return Optional.empty();
  }

  @Override
  public Sound deathSound() {
    return Sound.ZOMBIE_DEATH;
  }

  @Override
  public Sound fallSound() {
    return Sound.ZOMBIE_FALL;
  }

  @Override
  public Optional<Sound> landingSound() {
    return Optional.empty();
  }

  @Override
  public Optional<Sound> shoveSound() {
    return Optional.of(Sound.ZOMBIE_SHOVE);
  }

  @Override
  public List<SoundCue> soundsDue(Moment now, Randomness randomness) {
    riseIfDue(now);
    List<SoundCue> due = new ArrayList<>();
    if (isDown()) {
      return due;
    }
    if (!riseHeard) {
      due.add(SoundCue.at(Sound.ZOMBIE_RISE, position));
      riseHeard = true;
    }
    if (now.hasReached(nextMoan)) {
      due.add(SoundCue.at(randomness.oneOf(Sound.ZOMBIE_MOANS), position));
      nextMoan = now.plus(randomness.durationBetween(SHORTEST_MOAN_PAUSE, LONGEST_MOAN_PAUSE));
    }
    if (awake && !isResting(now) && now.hasReached(nextStep)) {
      due.add(SoundCue.at(nextShuffle, position));
      nextShuffle =
          nextShuffle == Sound.ZOMBIE_SHUFFLE_1 ? Sound.ZOMBIE_SHUFFLE_2 : Sound.ZOMBIE_SHUFFLE_1;
      nextStep = now.plus(randomness.durationBetween(SHORTEST_STEP, LONGEST_STEP));
    }
    return due;
  }

  private void planRisingAfter(ShotOutcome fatalShot, Moment now, Randomness randomness) {
    revival
        .filter(rising -> rising.allowsRisingAfter(risings, fatalShot, randomness))
        .ifPresent(rising -> {
          risesAt = Optional.of(now.plus(rising.delay(randomness)));
          lifePointsAfterRising = rising.lifePointsAfterRising(randomness);
        });
  }

  private void riseIfDue(Moment now) {
    Optional<Moment> dueRising = risesAt.filter(now::hasReached);
    if (dueRising.isEmpty()) {
      return;
    }
    Moment rose = dueRising.get();
    risesAt = Optional.empty();
    risings++;
    lifePoints = lifePointsAfterRising;
    awake = true;
    riseHeard = false;
    nextMoan = rose.plus(MOAN_AFTER_RISING);
    restUntilAtLeast(rose.plus(REST_AFTER_RISING));
  }

  private void moveUnlessStationary(Position destination) {
    if (!pace.isStationary()) {
      position = destination;
    }
  }

  private Distance distanceLeftToBite(Position prey) {
    return position.distanceTo(prey).reducedBy(BITE_REACH);
  }

  private void restUntilAtLeast(Moment end) {
    if (end.hasReached(restingUntil)) {
      restingUntil = end;
    }
    lastMoved = restingUntil;
    nextStep = restingUntil;
  }

  private boolean isResting(Moment now) {
    return !now.hasReached(restingUntil);
  }
}
