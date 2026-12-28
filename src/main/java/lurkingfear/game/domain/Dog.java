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

  private final Speed pace;
  private final Randomness randomness;
  private Position position;
  private Angle heading = new Angle(0);
  private DogPhase phase = DogPhase.REACHING_ORBIT;
  private DogPhase phaseAfterDaze = DogPhase.REACHING_ORBIT;
  private Moment dazedUntil;
  private Moment lastMoved;
  private Position landing;
  private Orbit orbit;
  private int lifePoints;
  private boolean barkDue = true;
  private boolean growlDue;
  private Moment nextPaw;
  private Moment nextGrowl;
  private Sound nextPawSound = Sound.DOG_PAWS_1;

  private Dog(Position spot, DogKind kind, Moment appeared, Randomness randomness) {
    this.pace = kind.pace();
    this.randomness = randomness;
    this.position = spot;
    this.landing = spot;
    this.lifePoints = kind.lifePoints(randomness);
    this.orbit = Orbit.random(randomness);
    this.dazedUntil = appeared;
    this.lastMoved = appeared;
    this.nextPaw = appeared;
    this.nextGrowl =
        appeared.plus(randomness.durationBetween(SHORTEST_GROWL_PAUSE, LONGEST_GROWL_PAUSE));
  }

  public static Dog appear(Position spot, DogKind kind, Moment now, Randomness randomness) {
    return new Dog(spot, kind, now, randomness);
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
    switch (phase) {
      case APPROACHING -> approach(prey, step);
      case LEAPING -> {
        return leap(prey, step);
      }
      case LEAPING_PAST -> leapPast(step);
      case RUNNING_OFF -> runOff(prey, step);
      case REACHING_ORBIT -> reachOrbit(prey, step);
      case CIRCLING -> circle(prey, step);
      case DAZED -> recover(now);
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
    if (turnedAgainstSight.magnitude() < HEAD_HIDDEN_BELOW_DEGREES) {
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

  private void approach(Position prey, Distance step) {
    heading = position.bearingTo(prey);
    Distance leftToLeap = position.distanceTo(prey).reducedBy(LEAP_DISTANCE);
    if (fallsShortOf(step, leftToLeap)) {
      position = position.towards(prey, step);
      return;
    }
    position = position.towards(prey, leftToLeap);
    phase = DogPhase.LEAPING;
    barkDue = true;
  }

  private Optional<Bite> leap(Position prey, Distance step) {
    heading = position.bearingTo(prey);
    Distance leftToBite = position.distanceTo(prey).reducedBy(BITE_REACH);
    if (fallsShortOf(step, leftToBite)) {
      position = position.towards(prey, step);
      return Optional.empty();
    }
    position = position.towards(prey, leftToBite);
    Bite bite = new Bite(position);
    passBy(prey);
    return Optional.of(bite);
  }

  private void passBy(Position prey) {
    double swerve =
        SMALLEST_SWERVE_DEGREES
            + (LARGEST_SWERVE_DEGREES - SMALLEST_SWERVE_DEGREES) * randomness.fraction();
    double towardsSide = randomness.fraction() < EVEN_CHANCE ? -swerve : swerve;
    Angle passing = new Angle(heading.degrees() + towardsSide);
    landing = prey.ahead(passing, LANDING_BEHIND_PREY);
    heading = position.bearingTo(landing);
    orbit = Orbit.random(randomness);
    phase = DogPhase.LEAPING_PAST;
  }

  private void leapPast(Distance step) {
    Distance leftToLand = position.distanceTo(landing);
    if (fallsShortOf(step, leftToLand)) {
      position = position.towards(landing, step);
      return;
    }
    position = landing;
    phase = DogPhase.RUNNING_OFF;
  }

  private void runOff(Position prey, Distance step) {
    Distance leftToOrbit = distanceAheadToOrbitAround(prey);
    if (fallsShortOf(step, leftToOrbit)) {
      position = position.ahead(heading, step);
      return;
    }
    position = position.ahead(heading, leftToOrbit);
    startCircling(prey);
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

  private void reachOrbit(Position prey, Distance step) {
    Distance apart = position.distanceTo(prey);
    Distance radius = orbit.radius();
    boolean outsideOrbit = radius.isShorterThan(apart);
    Distance leftToOrbit = outsideOrbit ? apart.reducedBy(radius) : radius.reducedBy(apart);
    heading = outsideOrbit ? position.bearingTo(prey) : prey.bearingTo(position);
    if (fallsShortOf(step, leftToOrbit)) {
      position = position.ahead(heading, step);
      return;
    }
    position = position.ahead(heading, leftToOrbit);
    startCircling(prey);
  }

  private void startCircling(Position prey) {
    phase = DogPhase.CIRCLING;
    heading = tangentAround(prey);
  }

  private void circle(Position prey, Distance step) {
    double degrees = Math.toDegrees(step.meters() / orbit.radius().meters());
    double turned = Math.min(degrees, orbit.degreesUntilNextStop());
    position = position.aroundBy(prey, orbit.turnedBy(turned));
    orbit = orbit.advancedBy(turned);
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

  private Angle tangentAround(Position prey) {
    return new Angle(prey.bearingTo(position).degrees() + orbit.turnedBy(QUARTER_TURN_DEGREES));
  }

  private void recover(Moment now) {
    if (now.hasReached(dazedUntil)) {
      phase = phaseAfterDaze;
    }
  }

  private DogPhase phaseResumedAfterDaze() {
    return switch (phase) {
      case APPROACHING -> DogPhase.APPROACHING;
      case LEAPING -> {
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
}
