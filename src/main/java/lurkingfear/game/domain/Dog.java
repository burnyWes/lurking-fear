package lurkingfear.game.domain;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public final class Dog implements Enemy {

  private static final Distance LEAP_DISTANCE = new Distance(2);
  private static final Distance BITE_REACH = new Distance(0.5);
  private static final Distance LANDING_BEHIND_PREY = new Distance(2);
  private static final Distance MEASURING_TOLERANCE = new Distance(1e-9);
  private static final Speed LEAP_SPEED = new Speed(2.5);
  private static final double SMALLEST_SWERVE_DEGREES = 10;
  private static final double LARGEST_SWERVE_DEGREES = 25;
  private static final double EVEN_CHANCE = 0.5;
  private static final Milliseconds DAZE = new Milliseconds(2000);
  private static final Distance PISTOL_LEAP_KNOCKBACK = new Distance(3);
  private static final Distance SHOTGUN_LEAP_KNOCKBACK = new Distance(5);
  private static final double BODY_HALF_WIDTH_METERS = 0.2;
  private static final double BODY_HALF_LENGTH_METERS = 0.5;
  private static final double HEAD_WIDTH_METERS = 0.14;
  private static final double HEAD_AHEAD_OF_CENTER_METERS = 0.43;
  private static final double HEAD_HIDDEN_BELOW_DEGREES = 45;
  private static final double QUARTER_TURN_DEGREES = 90;
  private static final Milliseconds SHORTEST_PAW_STEP = new Milliseconds(250);
  private static final Milliseconds LONGEST_PAW_STEP = new Milliseconds(350);
  private static final Milliseconds SHORTEST_GROWL_PAUSE = new Milliseconds(1500);
  private static final Milliseconds LONGEST_GROWL_PAUSE = new Milliseconds(3000);
  private static final Distance WALL_CLEARANCE = new Distance(BODY_HALF_WIDTH_METERS);
  private static final double STUCK_BELOW_SHARE_OF_STEP = 0.1;
  private static final Distance ON_ORBIT_TOLERANCE = new Distance(0.05);
  private static final double ORBIT_CORRECTION_DEGREES_PER_METER = 60;
  private static final double LARGEST_ORBIT_CORRECTION_DEGREES = 30;
  private static final double SWEEP_TOLERANCE_DEGREES = 1e-6;
  private static final double ROOM_TO_TURN_DEGREES = 45;
  private static final double STRAIGHT_AWAY_TOLERANCE_DEGREES = 30;

  private final Speed pace;
  private final boolean headExposed;
  private final Randomness randomness;
  private Position position;
  private Angle heading = new Angle(0);
  private final Milliseconds firstGrowlPause;
  private DogPhase phase = DogPhase.ASLEEP;
  private DogPhase phaseAfterDaze = DogPhase.REACHING_ORBIT;
  private Moment dazedUntil;
  private Moment lastMoved;
  private Position leapTarget;
  private Position landing;
  private Orbit orbit;
  private int lifePoints;
  private boolean barkDue;
  private boolean growlDue;
  private boolean missedLeap;
  private boolean landingDue;
  private Optional<Angle> reversedOnWallAt = Optional.empty();
  private boolean circledBeyondLeapDistance;
  private Moment nextPaw;
  private Moment nextGrowl;
  private Sound nextPawSound = Sound.DOG_PAWS_1;

  private Dog(Position spot, DogKind kind, Moment appeared, Randomness randomness) {
    this.pace = kind.pace();
    this.headExposed = kind.headExposed();
    this.randomness = randomness;
    this.position = spot;
    this.leapTarget = spot;
    this.landing = spot;
    this.lifePoints = kind.lifePoints(randomness);
    this.orbit = Orbit.random(randomness);
    this.dazedUntil = appeared;
    this.lastMoved = appeared;
    this.nextPaw = appeared;
    this.firstGrowlPause = randomness.durationBetween(SHORTEST_GROWL_PAUSE, LONGEST_GROWL_PAUSE);
    this.nextGrowl = appeared.plus(firstGrowlPause);
  }

  public static Dog appear(Position spot, DogKind kind, Moment now, Randomness randomness) {
    return new Dog(spot, kind, now, randomness);
  }

  public static Dog appearAwake(Position spot, DogKind kind, Moment now, Randomness randomness) {
    Dog awake = new Dog(spot, kind, now, randomness);
    awake.phase = DogPhase.TRACKING;
    return awake;
  }

  public DogPhase phase() {
    return phase;
  }

  public Angle heading() {
    return heading;
  }

  public Orbit orbit() {
    return orbit;
  }

  @Override
  public EnemyKind kind() {
    return EnemyKind.DOG;
  }

  @Override
  public Position position() {
    return position;
  }

  @Override
  public boolean isDead() {
    return lifePoints == 0;
  }

  @Override
  public boolean isDown() {
    return isDead();
  }

  @Override
  public Optional<Bite> hunt(Position prey, Arena arena, Moment now) {
    if (isDead()) {
      return Optional.empty();
    }
    Distance step = currentSpeed().over(now.since(lastMoved));
    lastMoved = now;
    if (phase == DogPhase.ASLEEP) {
      if (!arena.canSee(position, prey)) {
        return Optional.empty();
      }
      wakeUp(now);
    }
    if (phase.runsBySight() && !arena.canWalkStraight(position, prey)) {
      phase = DogPhase.TRACKING;
    }
    switch (phase) {
      case ASLEEP -> {}
      case TRACKING -> track(prey, arena, step);
      case APPROACHING -> approach(prey, arena, step);
      case LEAPING -> {
        return leap(prey, arena, step);
      }
      case LEAPING_PAST -> leapPast(arena, step);
      case RUNNING_OFF -> runOff(prey, arena, step);
      case REACHING_ORBIT -> reachOrbit(prey, arena, step);
      case CIRCLING -> circle(prey, arena, step);
      case DAZED -> recover(prey, arena, now);
    }
    return Optional.empty();
  }

  @Override
  public void take(ShotOutcome outcome, Damage damage, Moment now, Randomness unused) {
    if (isDead()) {
      throw new IllegalStateException("a dead dog cannot be shot");
    }
    switch (outcome) {
      case MISS -> {}
      case HIT -> lifePoints = Math.max(0, lifePoints - damage.lifePoints());
      case CRITICAL -> lifePoints = 0;
    }
  }

  @Override
  public Distance knockbackFrom(WeaponKind weapon) {
    if (phase != DogPhase.LEAPING) {
      return weapon.knockback();
    }
    return switch (weapon) {
      case PISTOL -> PISTOL_LEAP_KNOCKBACK;
      case SHOTGUN -> SHOTGUN_LEAP_KNOCKBACK;
    };
  }

  @Override
  public void stagger(Position landingSpot, Moment now) {
    if (phase == DogPhase.ASLEEP) {
      wakeUp(now);
    }
    Moment dazeEnd = now.plus(DAZE);
    if (phase != DogPhase.DAZED || dazeEnd.hasReached(dazedUntil)) {
      dazedUntil = dazeEnd;
    }
    phaseAfterDaze = phaseResumedAfterDaze();
    position = landingSpot;
    phase = DogPhase.DAZED;
    lastMoved = now;
  }

  @Override
  public Stride shoveAwayFrom(Position prey, Arena arena, Moment now) {
    return Stride.standingAt(position);
  }

  @Override
  public Silhouette silhouetteSeenFrom(Position viewer) {
    Angle turnedAgainstSight = heading.minus(viewer.bearingTo(position));
    double sine = Math.sin(turnedAgainstSight.radians());
    double cosine = Math.cos(turnedAgainstSight.radians());
    double halfWidth =
        BODY_HALF_LENGTH_METERS * Math.abs(sine) + BODY_HALF_WIDTH_METERS * Math.abs(cosine);
    LateralSpan body = new LateralSpan(-halfWidth, halfWidth);
    if (!headExposed || turnedAgainstSight.magnitude() < HEAD_HIDDEN_BELOW_DEGREES) {
      return new Silhouette(body, Optional.empty());
    }
    LateralSpan head = LateralSpan.around(HEAD_AHEAD_OF_CENTER_METERS * sine, HEAD_WIDTH_METERS);
    return new Silhouette(body, Optional.of(head));
  }

  @Override
  public List<SoundCue> soundsDue(Moment now, Randomness timing) {
    List<SoundCue> due = new ArrayList<>();
    if (isDead()) {
      return due;
    }
    if (landingDue) {
      landingSound().ifPresent(landed -> due.add(SoundCue.at(landed, position)));
      landingDue = false;
    }
    if (barkDue) {
      due.add(SoundCue.at(Sound.DOG_BARK, position));
      barkDue = false;
    }
    if (growlDue) {
      due.add(SoundCue.at(timing.oneOf(Sound.DOG_GROWLS), position));
      nextGrowl = now.plus(timing.durationBetween(SHORTEST_GROWL_PAUSE, LONGEST_GROWL_PAUSE));
      growlDue = false;
    }
    if (!phase.isRunning()) {
      return due;
    }
    if (now.hasReached(nextPaw)) {
      due.add(SoundCue.at(nextPawSound, position));
      nextPawSound = nextPawSound == Sound.DOG_PAWS_1 ? Sound.DOG_PAWS_2 : Sound.DOG_PAWS_1;
      nextPaw = now.plus(timing.durationBetween(SHORTEST_PAW_STEP, LONGEST_PAW_STEP));
    }
    if (now.hasReached(nextGrowl)) {
      due.add(SoundCue.at(timing.oneOf(Sound.DOG_GROWLS), position));
      nextGrowl = now.plus(timing.durationBetween(SHORTEST_GROWL_PAUSE, LONGEST_GROWL_PAUSE));
    }
    return due;
  }

  @Override
  public Optional<Sound> painSound() {
    return Optional.of(Sound.DOG_YELP);
  }

  @Override
  public Sound deathSound() {
    return Sound.DOG_DEATH;
  }

  @Override
  public Sound fallSound() {
    return Sound.DOG_FALL;
  }

  @Override
  public Optional<Sound> shoveSound() {
    return Optional.empty();
  }

  @Override
  public Optional<Sound> landingSound() {
    return Optional.of(Sound.ZOMBIE_FALL);
  }

  private Speed currentSpeed() {
    return phase == DogPhase.LEAPING || phase == DogPhase.LEAPING_PAST ? LEAP_SPEED : pace;
  }

  private void wakeUp(Moment now) {
    phase = DogPhase.REACHING_ORBIT;
    barkDue = true;
    if (now.hasReached(nextGrowl)) {
      nextGrowl = now.plus(firstGrowlPause);
    }
  }

  private void track(Position prey, Arena arena, Distance step) {
    if (arena.canWalkStraight(position, prey)) {
      orbit = Orbit.random(randomness);
      if (orbit.radius().isShorterThan(position.distanceTo(prey))) {
        phase = DogPhase.REACHING_ORBIT;
      } else {
        phase = DogPhase.APPROACHING;
        heading = position.bearingTo(prey);
      }
      return;
    }
    Position waypoint = arena.nextWaypoint(position, prey);
    heading = position.bearingTo(waypoint);
    move(arena, heading, step.shorterOf(position.distanceTo(waypoint)));
  }

  private void approach(Position prey, Arena arena, Distance step) {
    heading = position.bearingTo(prey);
    Distance leftToLeap = position.distanceTo(prey).reducedBy(LEAP_DISTANCE);
    if (fallsShortOf(step, leftToLeap)) {
      move(arena, heading, step);
      return;
    }
    move(arena, heading, leftToLeap);
    startLeap(prey);
  }

  private void startLeap(Position prey) {
    leapTarget = prey;
    heading = position.bearingTo(prey);
    phase = DogPhase.LEAPING;
    barkDue = true;
  }

  private Optional<Bite> leap(Position prey, Arena arena, Distance step) {
    Position takeoff = position;
    Distance leftToTarget = position.distanceTo(leapTarget);
    boolean reachesTarget = !fallsShortOf(step, leftToTarget);
    Distance intended = reachesTarget ? leftToTarget : step;
    Stride flight = move(arena, heading, intended);
    if (isWithinBiteReach(prey.distanceToSegment(takeoff, flight.reached()))) {
      position = prey.nearestPointOn(takeoff, flight.reached());
      Bite bite = new Bite(position);
      passBy(prey, arena, false);
      return Optional.of(bite);
    }
    if (isStuck(takeoff, flight, intended)) {
      orbit = Orbit.random(randomness);
      phase = DogPhase.RUNNING_OFF;
    } else if (reachesTarget) {
      passBy(leapTarget, arena, true);
    }
    return Optional.empty();
  }

  private static boolean isWithinBiteReach(Distance apart) {
    return !BITE_REACH.isShorterThan(apart.reducedBy(MEASURING_TOLERANCE));
  }

  private void passBy(Position passed, Arena arena, boolean missed) {
    double swerve =
        SMALLEST_SWERVE_DEGREES
            + (LARGEST_SWERVE_DEGREES - SMALLEST_SWERVE_DEGREES) * randomness.fraction();
    boolean leftByChance = randomness.fraction() < EVEN_CHANCE;
    Position leftLanding = passed.ahead(new Angle(heading.degrees() - swerve), LANDING_BEHIND_PREY);
    Position rightLanding =
        passed.ahead(new Angle(heading.degrees() + swerve), LANDING_BEHIND_PREY);
    double leftFree = freeFlightTo(leftLanding, arena);
    double rightFree = freeFlightTo(rightLanding, arena);
    boolean evenlyFree = Math.abs(leftFree - rightFree) <= MEASURING_TOLERANCE.meters();
    boolean landsLeft = evenlyFree ? leftByChance : leftFree > rightFree;
    landing = landsLeft ? leftLanding : rightLanding;
    heading = position.bearingTo(landing);
    orbit = Orbit.random(randomness);
    missedLeap = missed;
    phase = DogPhase.LEAPING_PAST;
  }

  private double freeFlightTo(Position target, Arena arena) {
    double wanted = position.distanceTo(target).meters();
    Distance toObstruction = arena.obstructionFrom(position, position.bearingTo(target)).distance();
    double free = toObstruction.meters() - WALL_CLEARANCE.meters();
    return Math.max(0, Math.min(wanted, free));
  }

  private void leapPast(Arena arena, Distance step) {
    Distance leftToLand = position.distanceTo(landing);
    boolean lands = !fallsShortOf(step, leftToLand);
    Stride flight = move(arena, heading, lands ? leftToLand : step);
    if (lands || flight.blocked()) {
      phase = DogPhase.RUNNING_OFF;
      landingDue = missedLeap;
    }
  }

  private void runOff(Position prey, Arena arena, Distance step) {
    Run run = runTowardsOrbit(arena, distanceAheadToOrbitAround(prey), step);
    if (run == Run.STUCK && !isHeadingAwayFrom(prey)) {
      heading = prey.bearingTo(position);
    } else if (run != Run.UNDER_WAY) {
      startCircling(prey);
    }
  }

  private boolean isHeadingAwayFrom(Position prey) {
    return heading.minus(prey.bearingTo(position)).magnitude() < STRAIGHT_AWAY_TOLERANCE_DEGREES;
  }

  private Run runTowardsOrbit(Arena arena, Distance leftToOrbit, Distance step) {
    boolean arrives = !fallsShortOf(step, leftToOrbit);
    Distance intended = arrives ? leftToOrbit : step;
    Position from = position;
    Stride stride = move(arena, heading, intended);
    if (arrives) {
      return Run.ARRIVED;
    }
    return isStuck(from, stride, intended) ? Run.STUCK : Run.UNDER_WAY;
  }

  private Distance distanceAheadToOrbitAround(Position prey) {
    double rightward = position.rightMeters() - prey.rightMeters();
    double ahead = position.aheadMeters() - prey.aheadMeters();
    double alongHeading =
        rightward * Math.sin(heading.radians()) + ahead * Math.cos(heading.radians());
    double radius = orbit.radius().meters();
    double insideBy = rightward * rightward + ahead * ahead - radius * radius;
    if (insideBy >= 0) {
      return new Distance(0);
    }
    return new Distance(-alongHeading + Math.sqrt(alongHeading * alongHeading - insideBy));
  }

  private void reachOrbit(Position prey, Arena arena, Distance step) {
    Distance apart = position.distanceTo(prey);
    Distance radius = orbit.radius();
    boolean outsideOrbit = radius.isShorterThan(apart);
    Distance leftToOrbit = outsideOrbit ? apart.reducedBy(radius) : radius.reducedBy(apart);
    heading = outsideOrbit ? position.bearingTo(prey) : prey.bearingTo(position);
    if (runTowardsOrbit(arena, leftToOrbit, step) != Run.UNDER_WAY) {
      startCircling(prey);
    }
  }

  private void startCircling(Position prey) {
    phase = DogPhase.CIRCLING;
    heading = tangentAround(prey);
    reversedOnWallAt = Optional.empty();
    circledBeyondLeapDistance = LEAP_DISTANCE.isShorterThan(position.distanceTo(prey));
  }

  private void circle(Position prey, Arena arena, Distance step) {
    Position from = position;
    double turned =
        Math.min(
            Math.toDegrees(step.meters() / orbit.radius().meters()), orbit.degreesUntilNextStop());
    Position aim =
        isOnOrbitAround(prey)
            ? position.aroundBy(prey, orbit.turnedBy(turned))
            : position.ahead(steeringAround(prey), step);
    Distance intended = position.distanceTo(aim).shorterOf(step);
    Stride stride = move(arena, position.bearingTo(aim), intended);
    boolean beyondLeapDistance = LEAP_DISTANCE.isShorterThan(position.distanceTo(prey));
    if (!beyondLeapDistance && circledBeyondLeapDistance) {
      startLeap(prey);
      return;
    }
    circledBeyondLeapDistance |= beyondLeapDistance;
    if (isStuck(from, stride, intended)) {
      turnAwayFromWall(prey);
      return;
    }
    orbit = orbit.advancedBy(degreesSweptAround(prey, from));
    if (orbit.isTurnaroundDue()) {
      orbit = orbit.turnedAround();
      growlDue = true;
    }
    heading = tangentAround(prey);
    if (orbit.isComplete()) {
      phase = DogPhase.APPROACHING;
      heading = position.bearingTo(prey);
    }
  }

  private boolean isOnOrbitAround(Position prey) {
    double offOrbit = position.distanceTo(prey).meters() - orbit.radius().meters();
    return Math.abs(offOrbit) <= ON_ORBIT_TOLERANCE.meters();
  }

  private Angle steeringAround(Position prey) {
    double offOrbit = position.distanceTo(prey).meters() - orbit.radius().meters();
    double correction =
        Math.min(
            LARGEST_ORBIT_CORRECTION_DEGREES,
            ORBIT_CORRECTION_DEGREES_PER_METER * Math.abs(offOrbit));
    double towardsOrbit = offOrbit > 0 ? correction : -correction;
    return new Angle(tangentAround(prey).degrees() + orbit.turnedBy(towardsOrbit));
  }

  private double degreesSweptAround(Position prey, Position from) {
    Angle swept = prey.bearingTo(position).minus(prey.bearingTo(from));
    double untilStop = orbit.degreesUntilNextStop();
    double progress = Math.max(0, Math.min(orbit.turnedBy(swept.degrees()), untilStop));
    return untilStop - progress < SWEEP_TOLERANCE_DEGREES ? untilStop : progress;
  }

  private void turnAwayFromWall(Position prey) {
    Angle bearingFromPrey = prey.bearingTo(position);
    boolean stuckBothWays =
        reversedOnWallAt
            .filter(reversal -> bearingFromPrey.minus(reversal).magnitude() < ROOM_TO_TURN_DEGREES)
            .isPresent();
    if (stuckBothWays) {
      phase = DogPhase.APPROACHING;
      heading = position.bearingTo(prey);
      return;
    }
    orbit = orbit.reversed();
    growlDue = true;
    reversedOnWallAt = Optional.of(bearingFromPrey);
    heading = tangentAround(prey);
  }

  private Angle tangentAround(Position prey) {
    return new Angle(prey.bearingTo(position).degrees() + orbit.turnedBy(QUARTER_TURN_DEGREES));
  }

  private Stride move(Arena arena, Angle direction, Distance distance) {
    Stride stride = arena.move(position, direction, distance, WALL_CLEARANCE);
    position = stride.reached();
    return stride;
  }

  private static boolean isStuck(Position from, Stride stride, Distance intended) {
    return stride.blocked()
        && from.distanceTo(stride.reached()).meters()
            < STUCK_BELOW_SHARE_OF_STEP * intended.meters();
  }

  private void recover(Position prey, Arena arena, Moment now) {
    if (now.hasReached(dazedUntil)) {
      phase = arena.canWalkStraight(position, prey) ? phaseAfterDaze : DogPhase.TRACKING;
    }
  }

  private DogPhase phaseResumedAfterDaze() {
    return switch (phase) {
      case APPROACHING -> DogPhase.APPROACHING;
      case LEAPING -> {
        orbit = Orbit.random(randomness);
        yield DogPhase.REACHING_ORBIT;
      }
      case ASLEEP, TRACKING -> {
        orbit = Orbit.random(randomness);
        yield DogPhase.REACHING_ORBIT;
      }
      case LEAPING_PAST, RUNNING_OFF, REACHING_ORBIT, CIRCLING -> DogPhase.REACHING_ORBIT;
      case DAZED -> phaseAfterDaze;
    };
  }

  private static boolean fallsShortOf(Distance step, Distance goal) {
    return step.isShorterThan(goal.reducedBy(MEASURING_TOLERANCE));
  }

  private enum Run {
    UNDER_WAY,
    ARRIVED,
    STUCK
  }
}
