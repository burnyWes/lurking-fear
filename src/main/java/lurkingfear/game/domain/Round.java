package lurkingfear.game.domain;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.ListIterator;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

public final class Round {

  private static final Milliseconds FALL_DELAY = new Milliseconds(1000);
  private static final Milliseconds HEARTBEAT_INTERVAL = new Milliseconds(800);
  private static final Milliseconds SHOVE_DELAY = new Milliseconds(500);
  private static final Milliseconds BITE_PROTECTION = new Milliseconds(2000);
  private static final Milliseconds KNOCKBACK_FLIGHT = new Milliseconds(300);
  private static final Milliseconds GOAL_PING_INTERVAL = new Milliseconds(3000);
  private static final Milliseconds HINT_REPEAT_PAUSE = new Milliseconds(10_000);
  private static final Milliseconds BOSS_BREAKING_IN = new Milliseconds(800);

  private final RoundRules rules;
  private final Randomness randomness;
  private final Moment started;
  private Position player;
  private final Arsenal arsenal;
  private final AimAssist aimAssist = new AimAssist();
  private final List<Bullet> bulletsInFlight = new ArrayList<>();
  private final List<Enemy> enemies = new ArrayList<>();
  private final Map<Enemy, Emitter> emitters = new IdentityHashMap<>();
  private final List<ScheduledCue> scheduled = new ArrayList<>();
  private Optional<Moment> nextSpawn = Optional.empty();
  private Optional<Moment> nextHeartbeat = Optional.empty();
  private Optional<Moment> protectedFromBitesUntil = Optional.empty();
  private PlayerHealth health;
  private int medikits;
  private Optional<Moment> finished = Optional.empty();
  private RoundEnding ending = RoundEnding.CLEARED;
  private boolean aimNeedsSettling = true;
  private int enemiesSpawned;
  private Kills kills = Kills.none();
  private int shotsFired;
  private int hits;
  private int headshots;
  private Optional<WalkDirection> walking = Optional.empty();
  private boolean leaningOnWall;
  private Moment lastWalked;
  private Moment nextStep;
  private Optional<Moment> nextGoalPing;
  private final Goals goals;
  private final Optional<Safe> safe;
  private boolean standingAtSafe;
  private boolean safeJustReached;
  private Optional<FieldNumber> fieldDueToSpeak = Optional.empty();
  private boolean fieldSpeaking;
  private boolean goalPingAfterSpeech;
  private Optional<HintField> standingOnHint = Optional.empty();
  private Optional<HintField> speakingHint = Optional.empty();
  private Optional<Moment> nextHintRepeat = Optional.empty();
  private boolean triggerFired;
  private Optional<Moment> bossDueAt = Optional.empty();
  private Optional<Fixture> brokenWindow = Optional.empty();
  private final Map<Fixture, Moment> nextFixtureSounds = new LinkedHashMap<>();
  private final ExploredMap explored;
  private final Set<FindSpotLetter> emptiedSpots = new HashSet<>();

  private Round(RoundRules rules, Moment started, Randomness randomness, Loadout loadout) {
    this.rules = rules;
    this.randomness = randomness;
    this.started = started;
    this.arsenal = new Arsenal(loadout);
    this.health = loadout.health();
    this.medikits = loadout.medikits();
    if (health.isOnTheBrink() && !rules.invulnerable()) {
      nextHeartbeat = Optional.of(started);
    }
    this.player = rules.player();
    this.explored = new ExploredMap(rules.arena(), rules.exit());
    explored.reveal(tileUnderPlayer());
    this.lastWalked = started;
    this.nextStep = started;
    this.goals = new Goals(rules.goals());
    this.nextGoalPing = goals.pinging().map(goal -> started);
    this.standingAtSafe = goals.isSafeAt(tileUnderPlayer());
    if (rules.placements().isEmpty()) {
      spawn(started);
    } else {
      rules.placements().forEach(placement -> appear(placement.kind(), placement.spot(), started));
    }
    planFirstFixtureSounds();
    this.safe = rules.safe().map(tile -> Safe.rolled(randomness));
  }

  public static Round under(RoundRules rules, Moment now, Randomness randomness) {
    return under(rules, now, randomness, Loadout.fresh());
  }

  public static Round under(RoundRules rules, Moment now, Randomness randomness, Loadout loadout) {
    return new Round(rules, now, randomness, loadout);
  }

  public static Round tutorial(Moment now, Randomness randomness) {
    return under(RoundRules.tutorial(), now, randomness);
  }

  public static Round arcade(Moment now, Randomness randomness) {
    return under(RoundRules.arcade(), now, randomness);
  }

  public static Round story(StoryLevel level, Moment now, Randomness randomness) {
    return story(level, now, randomness, Loadout.fresh());
  }

  public static Round story(StoryLevel level, Moment now, Randomness randomness, Loadout loadout) {
    return under(RoundRules.story(level), now, randomness, loadout);
  }

  public static Round random(GeneratedLevel level, Moment now, Randomness randomness) {
    return under(RoundRules.random(level), now, randomness);
  }

  public boolean allowsWalking() {
    return rules.walkingPace().isPresent() && !isOver();
  }

  public void startWalking(Moment now, WalkDirection direction) {
    if (!allowsWalking()) {
      return;
    }
    walking = Optional.of(direction);
    leaningOnWall = false;
    lastWalked = now;
    nextStep = now;
  }

  public void stopWalking() {
    walking = Optional.empty();
    leaningOnWall = false;
  }

  public List<WallHum> wallHums() {
    if (!allowsWalking()) {
      return List.of();
    }
    return rules.arena().wallHumsAround(player);
  }

  public List<WindowGlow> windowGlows(Heading heading) {
    if (!allowsWalking()) {
      return List.of();
    }
    return rules.arena().windowsInSightOf(player).stream()
        .map(window -> WindowGlow.of(window, player, heading))
        .flatMap(Optional::stream)
        .toList();
  }

  public List<AmbientSound> ambience() {
    if (!allowsWalking()) {
      return List.of();
    }
    return rules.arena().ambienceAround(player, brokenWindows());
  }

  private Set<Fixture> brokenWindows() {
    return brokenWindow.map(Set::of).orElse(Set.of());
  }

  public Optional<Inspection> inspect(Angle facing) {
    if (!allowsWalking()) {
      return Optional.empty();
    }
    return rules.arena().inspectableAhead(player, facing).map(this::inspectionOf);
  }

  private Inspection inspectionOf(Inspected inspected) {
    return switch (inspected) {
      case Inspected.Obstacle obstacle ->
          rules
              .finds()
              .letterAt(obstacle.tile())
              .map(this::searchSpot)
              .orElseGet(() -> new Inspection.Plain(obstacle.barrier()));
      case Inspected.Window window ->
          new Inspection.Window(brokenWindow.filter(window.window()::equals).isPresent());
    };
  }

  private Inspection searchSpot(FindSpotLetter letter) {
    Optional<Find> find = rules.finds().findOf(letter);
    if (find.isEmpty()) {
      return new Inspection.Spot(letter, false, Optional.empty());
    }
    if (!emptiedSpots.add(letter)) {
      return new Inspection.Spot(letter, true, Optional.empty());
    }
    receive(find.get());
    return new Inspection.Spot(letter, false, find);
  }

  private void receive(Find find) {
    switch (find.kind()) {
      case PISTOL_ROUNDS -> arsenal.stock(WeaponKind.PISTOL, find.amount());
      case SHOTGUN_SHELLS -> arsenal.stock(WeaponKind.SHOTGUN, find.amount());
      case MEDIKIT -> medikits += find.amount();
      case SHOTGUN -> arsenal.armShotgun();
    }
  }

  public List<Set<Tile>> remainingFindAreas() {
    return rules.finds().holdingFinds().stream()
        .filter(letter -> !emptiedSpots.contains(letter))
        .map(letter -> FindArea.around(rules.arena(), rules.finds().tilesOf(letter)))
        .distinct()
        .toList();
  }

  public Position playerPosition() {
    return player;
  }

  public ExploredMap exploredMap() {
    return explored;
  }

  public List<SoundCue> advance(Moment now, Angle aim) {
    List<SoundCue> cues = new ArrayList<>(releaseScheduledBy(now));
    if (isOver()) {
      return cues;
    }
    cues.addAll(landBullets(now));
    if (isOver()) {
      return cues;
    }
    cues.addAll(walk(now, aim));
    explored.reveal(tileUnderPlayer());
    if (hasReachedExit()) {
      reachExit(now);
      return cues;
    }
    noticeTheSafe();
    noticeHintFields(now);
    noticeChainFields();
    cues.addAll(noticeTrigger(now));
    cues.addAll(bossArrivesWhenDue(now));
    cues.addAll(goalPingDue(now));
    cues.addAll(fixtureSoundsDue(now));
    planNextSpawn(now);
    if (nextSpawn.filter(now::hasReached).isPresent()) {
      spawn(now);
    }
    for (Enemy enemy : enemies) {
      Optional<Bite> bite = enemy.hunt(player, rules.arena(), now);
      if (bite.isPresent() && !isProtectedFromBites(now)) {
        cues.addAll(suffer(bite.get(), enemy, now));
      }
      if (isOver()) {
        return cues;
      }
    }
    for (Enemy enemy : enemies) {
      Emitter emitter = emitters.get(enemy);
      enemy.soundsDue(now, randomness).stream()
          .map(cue -> cue.sound().followsItsSource() ? cue.followedBy(emitter) : cue)
          .map(this::muffledUnlessInSight)
          .forEach(cues::add);
    }
    cues.addAll(heartbeatDue(now));
    cues.addAll(followAim(aim));
    return cues;
  }

  public Map<Emitter, Position> emitterPositions() {
    Map<Emitter, Position> positions = new LinkedHashMap<>();
    for (Enemy enemy : enemies) {
      positions.put(emitters.get(enemy), enemy.position());
    }
    return positions;
  }

  public Optional<Safe> safeReached() {
    if (!safeJustReached) {
      return Optional.empty();
    }
    safeJustReached = false;
    return safe;
  }

  public Optional<FieldNumber> fieldToSpeak() {
    Optional<FieldNumber> due = fieldDueToSpeak;
    fieldDueToSpeak = Optional.empty();
    return due;
  }

  public boolean awaitsFieldSpeech() {
    return fieldSpeaking;
  }

  public void fieldSpoken(Moment now) {
    if (!fieldSpeaking) {
      return;
    }
    fieldSpeaking = false;
    speakingHint = Optional.empty();
    if (goalPingAfterSpeech) {
      goalPingAfterSpeech = false;
      nextGoalPing = goals.pinging().map(goal -> now);
    }
    if (standingOnHint.isPresent()) {
      nextHintRepeat = Optional.of(now.plus(HINT_REPEAT_PAUSE));
    }
  }

  public Set<Tile> pingingGoalTiles() {
    return goals.pinging().map(Goal::shownTiles).orElse(Set.of());
  }

  public void leaveSafe() {
    safe.ifPresent(Safe::leave);
  }

  public void openSafe(Moment now) {
    if (safe.filter(Safe::isOpen).isEmpty()) {
      throw new IllegalStateException("only an opened safe clears the way to the exit");
    }
    goals.safeOpened();
    standingAtSafe = false;
    nextGoalPing = goals.pinging().map(goal -> now);
  }

  public void settleAim() {
    aimNeedsSettling = true;
  }

  public List<SoundCue> shoot(Angle aim, Moment now) {
    requireRunning();
    WeaponKind weapon = arsenal.drawn();
    return switch (arsenal.pullTrigger(now)) {
      case FIRED -> fire(weapon, aim, now);
      case CLICKED_EMPTY -> List.of(SoundCue.atListener(weapon.emptySound()));
      case BLOCKED_BY_RELOAD, NOT_READY -> List.of();
    };
  }

  public List<SoundCue> reload(Moment now) {
    requireRunning();
    WeaponKind weapon = arsenal.drawn();
    return switch (arsenal.reload(now)) {
      case STARTED -> startReloading(weapon, now);
      case MAGAZINE_ALREADY_FULL -> List.of(SoundCue.atListener(weapon.magazineInSound()));
      case NO_RESERVE -> List.of(SoundCue.atListener(weapon.emptySound()));
      case ALREADY_RELOADING, NOT_READY -> List.of();
    };
  }

  public boolean hasSecondWeapon() {
    return arsenal.hasSecondWeapon();
  }

  public List<SoundCue> switchWeapon(Moment now) {
    requireRunning();
    WeaponKind holstered = arsenal.drawn();
    Optional<WeaponKind> drawn = arsenal.switchWeapon(now);
    if (drawn.isEmpty()) {
      return List.of();
    }
    scheduled.removeIf(cue -> cue.cue().sound() == holstered.magazineInSound());
    return List.of(SoundCue.atListener(drawn.get().switchSound()));
  }

  public MedikitUse useMedikit() {
    requireRunning();
    if (health.isFull()) {
      return MedikitUse.UNHURT;
    }
    if (medikits == 0) {
      return MedikitUse.NONE_CARRIED;
    }
    medikits--;
    health = health.healed();
    nextHeartbeat = Optional.empty();
    return MedikitUse.HEALED;
  }

  public PlayerStatus status(Moment now) {
    WeaponStatus weapon = arsenal.status(now);
    Optional<Integer> countedMedikits = weapon.reserve().map(limitedReserve -> medikits);
    return new PlayerStatus(weapon, health, countedMedikits, rules.invulnerable());
  }

  public Loadout loadout(Moment now) {
    return arsenal.loadout(now, health, medikits);
  }

  public WeaponKind drawnWeapon() {
    return arsenal.drawn();
  }

  public boolean isOver() {
    return finished.isPresent();
  }

  public Optional<RoundEnding> ending() {
    return finished.map(end -> ending);
  }

  public boolean statisticsDue(Moment now) {
    return finished.filter(end -> now.hasReached(end.plus(ending.statisticsPause()))).isPresent();
  }

  public RoundStatistics statistics() {
    Moment end =
        finished.orElseThrow(() -> new IllegalStateException("the round is still running"));
    return new RoundStatistics(ending, kills, end.since(started), shotsFired, hits, headshots);
  }

  private List<SoundCue> walk(Moment now, Angle aim) {
    if (walking.isEmpty()) {
      return List.of();
    }
    WalkDirection direction = walking.get();
    Speed pace = direction.paceFrom(rules.walkingPace().orElseThrow());
    Stride stride =
        rules.arena().walk(player, direction.heading(aim), pace.over(now.since(lastWalked)));
    lastWalked = now;
    player = stride.reached();
    List<SoundCue> cues = new ArrayList<>();
    boolean stepDue = now.hasReached(nextStep);
    if (stepDue) {
      cues.add(SoundCue.atListener(randomness.oneOf(Sound.PLAYER_STEPS)));
      nextStep = now.plus(direction.stepInterval());
    }
    if (stride.headOn() && (stepDue || !leaningOnWall)) {
      cues.add(SoundCue.atListener(Sound.WALL_BUMP));
    }
    leaningOnWall = stride.blocked();
    return cues;
  }

  private Tile tileUnderPlayer() {
    return new Tile((int) Math.floor(player.rightMeters()), (int) Math.floor(player.aheadMeters()));
  }

  private boolean hasReachedExit() {
    return goals.isOpenExitAt(tileUnderPlayer());
  }

  private void noticeTheSafe() {
    boolean atSafe = goals.isSafeAt(tileUnderPlayer());
    if (atSafe && !standingAtSafe) {
      safeJustReached = true;
    }
    standingAtSafe = atSafe;
  }

  private void noticeHintFields(Moment now) {
    Tile standingOn = tileUnderPlayer();
    Optional<HintField> hint =
        rules.hints().stream().filter(field -> field.covers(standingOn)).findFirst();
    boolean entered = hint.isPresent() && !hint.equals(standingOnHint);
    standingOnHint = hint;
    if (hint.isEmpty()) {
      nextHintRepeat = Optional.empty();
      return;
    }
    boolean stillSpeaking = hint.equals(speakingHint);
    if ((entered && !stillSpeaking) || nextHintRepeat.filter(now::hasReached).isPresent()) {
      nextHintRepeat = Optional.empty();
      speak(hint.get().number());
      speakingHint = hint;
    }
  }

  private void noticeChainFields() {
    goals
        .reachFieldAt(tileUnderPlayer())
        .ifPresent(field -> {
          nextGoalPing = Optional.empty();
          goalPingAfterSpeech = true;
          speak(field);
        });
  }

  private List<SoundCue> noticeTrigger(Moment now) {
    Optional<TriggerField> armed =
        rules.trigger().filter(trigger -> !triggerFired && trigger.isArmedBy(goals));
    if (armed.filter(trigger -> trigger.covers(tileUnderPlayer())).isEmpty()) {
      return List.of();
    }
    triggerFired = true;
    bossDueAt = Optional.of(now.plus(BOSS_BREAKING_IN));
    Fixture window = armed.get().window();
    brokenWindow = Optional.of(window);
    SoundCue shatter = SoundCue.at(Sound.WINDOW_SHATTER, window.spot());
    boolean windowInSight = rules.arena().windowsInSightOf(player).contains(window);
    return List.of(windowInSight ? shatter : shatter.behindWall());
  }

  private List<SoundCue> bossArrivesWhenDue(Moment now) {
    if (bossDueAt.filter(now::hasReached).isEmpty()) {
      return List.of();
    }
    bossDueAt = Optional.empty();
    Position entrance = rules.trigger().orElseThrow().entrance();
    enter(Dog.appearAwake(entrance, rules.boss(), now, randomness));
    return List.of(
        muffledUnlessInSight(SoundCue.at(Sound.DOG_FALL, entrance)),
        muffledUnlessInSight(SoundCue.at(Sound.DOG_BARK, entrance)));
  }

  private void speak(FieldNumber field) {
    fieldDueToSpeak = Optional.of(field);
    fieldSpeaking = true;
    speakingHint = Optional.empty();
  }

  private void reachExit(Moment now) {
    finish(now, RoundEnding.EXIT_REACHED);
    bulletsInFlight.clear();
    scheduled.clear();
    stopWalking();
  }

  private List<SoundCue> goalPingDue(Moment now) {
    if (fieldSpeaking || nextGoalPing.filter(now::hasReached).isEmpty()) {
      return List.of();
    }
    Optional<Goal> pinging = goals.pinging();
    if (pinging.isEmpty()) {
      nextGoalPing = Optional.empty();
      return List.of();
    }
    nextGoalPing = Optional.of(now.plus(GOAL_PING_INTERVAL));
    Position goal = pinging.get().pingSpotIn(rules.arena());
    return List.of(muffledUnlessInSight(SoundCue.at(Sound.EXIT_PING, goal)));
  }

  private void planFirstFixtureSounds() {
    for (Fixture fixture : rules.arena().fixtures()) {
      fixture
          .kind()
          .recurrence()
          .ifPresent(recurrence ->
              nextFixtureSounds.put(fixture, started.plus(recurrence.pauseFrom(randomness))));
    }
  }

  private List<SoundCue> fixtureSoundsDue(Moment now) {
    List<SoundCue> cues = new ArrayList<>();
    nextFixtureSounds.replaceAll((fixture, due) -> {
      if (!now.hasReached(due)) {
        return due;
      }
      Recurrence recurrence = fixture.kind().recurrence().orElseThrow();
      Loudness loudness = fixture.loudnessFor(player);
      if (!loudness.isSilent()) {
        SoundCue sound = SoundCue.at(recurrence.soundFrom(randomness), fixture.spot());
        cues.add(muffledUnlessInSight(sound.quieter(loudness)));
      }
      return now.plus(recurrence.pauseFrom(randomness));
    });
    return cues;
  }

  private SoundCue muffledUnlessInSight(SoundCue cue) {
    boolean hidden =
        cue.source().filter(source -> !rules.arena().canSee(player, source)).isPresent();
    return hidden ? cue.behindWall() : cue;
  }

  private List<Enemy> enemiesInSight() {
    return standingEnemies().stream()
        .filter(enemy -> rules.arena().canSee(player, enemy.position()))
        .toList();
  }

  private List<Enemy> standingEnemies() {
    return enemies.stream().filter(enemy -> !enemy.isDown()).toList();
  }

  private List<SoundCue> suffer(Bite bite, Enemy biter, Moment now) {
    protectedFromBitesUntil = Optional.of(now.plus(BITE_PROTECTION));
    if (!rules.invulnerable()) {
      loseHealth(now);
    }
    if (isOver()) {
      return List.of(SoundCue.atListener(Sound.PLAYER_DEATH));
    }
    shoveAwayAround(bite, biter, now);
    return List.of(
        SoundCue.at(Sound.ZOMBIE_BITE, bite.spot()), SoundCue.atListener(Sound.PLAYER_HURT));
  }

  private void loseHealth(Moment now) {
    health = health.afterBite();
    if (health.isOnTheBrink()) {
      nextHeartbeat = Optional.of(now.plus(HEARTBEAT_INTERVAL));
    }
    if (health.isDead()) {
      finish(now, RoundEnding.PLAYER_KILLED);
      bulletsInFlight.clear();
      scheduled.clear();
    }
  }

  private List<SoundCue> followAim(Angle aim) {
    if (aimNeedsSettling) {
      aimAssist.settle(aim, player, arsenal.drawn(), enemiesInSight());
      aimNeedsSettling = false;
      return List.of();
    }
    return aimAssist.follow(aim, player, arsenal.drawn(), enemiesInSight()).stream()
        .map(SoundCue::atListener)
        .toList();
  }

  private List<SoundCue> heartbeatDue(Moment now) {
    if (nextHeartbeat.filter(now::hasReached).isEmpty()) {
      return List.of();
    }
    nextHeartbeat = Optional.of(now.plus(HEARTBEAT_INTERVAL));
    return List.of(SoundCue.atListener(Sound.HEARTBEAT));
  }

  private List<SoundCue> startReloading(WeaponKind weapon, Moment now) {
    schedule(SoundCue.atListener(weapon.magazineInSound()), now.plus(weapon.magazineInStart()));
    return List.of(SoundCue.atListener(weapon.magazineOutSound()));
  }

  private void schedule(SoundCue cue, Moment due) {
    scheduled.add(new ScheduledCue(cue, due));
  }

  private List<SoundCue> releaseScheduledBy(Moment now) {
    List<SoundCue> due =
        scheduled.stream().filter(cue -> cue.isDueBy(now)).map(ScheduledCue::cue).toList();
    scheduled.removeIf(cue -> cue.isDueBy(now));
    return due;
  }

  private boolean isProtectedFromBites(Moment now) {
    return protectedFromBitesUntil.filter(until -> !now.hasReached(until)).isPresent();
  }

  private void shoveAwayAround(Bite bite, Enemy biter, Moment now) {
    ShoveZone zone = ShoveZone.around(player, bite.spot());
    for (Enemy enemy : standingEnemies()) {
      if (zone.reaches(enemy.position())) {
        Stride recoil = enemy.shoveAwayFrom(player, rules.arena(), now);
        scheduleWallBumpAfter(recoil, now);
      }
    }
    biter
        .shoveSound()
        .ifPresent(shove -> schedule(SoundCue.at(shove, bite.spot()), now.plus(SHOVE_DELAY)));
  }

  private void scheduleWallBumpAfter(Stride flight, Moment now) {
    if (flight.blocked()) {
      schedule(SoundCue.at(Sound.WALL_BUMP, flight.reached()), now.plus(KNOCKBACK_FLIGHT));
    }
  }

  private void finish(Moment now, RoundEnding how) {
    finished = Optional.of(now);
    ending = how;
  }

  private List<SoundCue> fire(WeaponKind weapon, Angle aim, Moment now) {
    shotsFired++;
    bulletsInFlight.add(
        new Bullet(player, aim, now, weapon, rules.arena().wallHitFrom(player, aim)));
    return List.of(SoundCue.atListener(weapon.shotSound()));
  }

  private List<SoundCue> landBullets(Moment now) {
    List<SoundCue> cues = new ArrayList<>();
    ListIterator<Bullet> flying = bulletsInFlight.listIterator();
    while (flying.hasNext() && !isOver()) {
      cues.addAll(land(flying.next(), flying, now));
    }
    if (isOver()) {
      bulletsInFlight.clear();
    }
    return cues;
  }

  private List<SoundCue> land(Bullet bullet, ListIterator<Bullet> flying, Moment now) {
    List<SoundCue> cues = new ArrayList<>();
    Bullet landing = bullet;
    for (Enemy target : targetsDueToJudge(bullet, now)) {
      ShotOutcome outcome = landing.outcomeAgainst(target);
      if (!outcome.isHit()) {
        landing = landing.judged(target.position());
        continue;
      }
      Bullet flyingOn = landing.afterStriking(target);
      cues.addAll(strike(target, outcome, landing.weapon(), now));
      if (!landing.piercesTargets() || isOver()) {
        flying.remove();
        return cues;
      }
      landing = flyingOn;
    }
    flying.set(landing);
    cues.addAll(flyOn(landing, flying, now));
    return cues;
  }

  private List<Enemy> targetsDueToJudge(Bullet bullet, Moment now) {
    return standingEnemies().stream()
        .filter(target -> bullet.isDueToJudge(target, now))
        .filter(target -> rules.arena().canSee(bullet.origin(), target.position()))
        .sorted(Comparator.comparingDouble(target -> player.distanceTo(target.position()).meters()))
        .toList();
  }

  private List<SoundCue> strike(Enemy target, ShotOutcome outcome, WeaponKind weapon, Moment now) {
    target.take(outcome, weapon.damage(), now, randomness);
    count(outcome);
    List<SoundCue> cues = new ArrayList<>();
    cues.add(SoundCue.at(impactOf(outcome), target.position()));
    if (target.isDown()) {
      cues.add(SoundCue.at(target.deathSound(), target.position()));
      schedule(SoundCue.at(target.fallSound(), target.position()), now.plus(FALL_DELAY));
      aimNeedsSettling = true;
      if (target.isDead()) {
        bury(target, now);
      }
      return cues;
    }
    target.painSound().ifPresent(pain -> cues.add(SoundCue.at(pain, target.position())));
    Distance knockback = target.knockbackFrom(weapon);
    if (new Distance(0).isShorterThan(knockback)) {
      Stride flight = rules.arena().shoved(player, target.position(), knockback);
      target.stagger(flight.reached(), now);
      target
          .landingSound()
          .ifPresent(landing ->
              schedule(SoundCue.at(landing, target.position()), now.plus(KNOCKBACK_FLIGHT)));
      if (target.position().equals(flight.reached())) {
        scheduleWallBumpAfter(flight, now);
      }
    }
    return cues;
  }

  private static List<SoundCue> flyOn(Bullet bullet, ListIterator<Bullet> flying, Moment now) {
    if (!bullet.hasReachedWall(now)) {
      return List.of();
    }
    flying.remove();
    if (!bullet.bringsWallImpact()) {
      return List.of();
    }
    return List.of(SoundCue.at(Sound.WALL_IMPACT, bullet.wallHit()));
  }

  private void count(ShotOutcome outcome) {
    if (outcome.isHit()) {
      hits++;
    }
    if (outcome == ShotOutcome.CRITICAL) {
      headshots++;
    }
  }

  private static Sound impactOf(ShotOutcome outcome) {
    return outcome == ShotOutcome.CRITICAL ? Sound.HEADSHOT : Sound.BODY_IMPACT;
  }

  private void bury(Enemy dead, Moment now) {
    enemies.remove(dead);
    emitters.remove(dead);
    kills = kills.plus(dead.kind());
    aimNeedsSettling = true;
    if (rules.isClearedAfter(kills.total())) {
      finish(now, RoundEnding.CLEARED);
    } else {
      planNextSpawn(now);
    }
  }

  private void spawn(Moment now) {
    nextSpawn = Optional.empty();
    if (!rules.allowsAnotherEnemyAfter(enemiesSpawned)) {
      return;
    }
    rules
        .schedule()
        .nextKind(Headcount.of(enemies), now.since(started), kills, randomness)
        .ifPresent(kind -> appear(kind, now));
    planNextSpawn(now);
  }

  private void appear(EnemyKind kind, Moment now) {
    appear(kind, rules.enemySpawn().spotFor(enemiesSpawned, randomness), now);
  }

  private void appear(EnemyKind kind, Position spot, Moment now) {
    enter(rules.blueprintOf(kind).appear(spot, now, randomness));
  }

  private void enter(Enemy appeared) {
    enemies.add(appeared);
    emitters.put(appeared, new Emitter(enemiesSpawned));
    enemiesSpawned++;
  }

  private void planNextSpawn(Moment now) {
    SpawnSchedule schedule = rules.schedule();
    if (!rules.allowsAnotherEnemyAfter(enemiesSpawned)
        || !schedule.hasRoomBeside(Headcount.of(enemies), now.since(started), kills)) {
      nextSpawn = Optional.empty();
    } else if (nextSpawn.isEmpty()) {
      nextSpawn = Optional.of(now.plus(schedule.pauseFrom(randomness)));
    }
  }

  private void requireRunning() {
    if (isOver()) {
      throw new IllegalStateException("the round is over");
    }
  }
}
