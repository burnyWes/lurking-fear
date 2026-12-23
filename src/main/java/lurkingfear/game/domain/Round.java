package lurkingfear.game.domain;

import java.util.ArrayList;
import java.util.List;
import java.util.ListIterator;
import java.util.Optional;

public final class Round {

  private final RoundRules rules;
  private final Randomness randomness;
  private final Moment started;
  private final Position player;
  private final Arsenal arsenal = new Arsenal();
  private final List<Bullet> bulletsInFlight = new ArrayList<>();
  private Optional<Zombie> zombie;
  private Moment nextSpawn;
  private PlayerHealth health = PlayerHealth.full();
  private Optional<Moment> finished = Optional.empty();
  private RoundEnding ending = RoundEnding.CLEARED;
  private int zombiesKilled;
  private int shotsFired;
  private int hits;
  private int headshots;

  private Round(RoundRules rules, Moment started, Randomness randomness) {
    this.rules = rules;
    this.randomness = randomness;
    this.started = started;
    this.player = rules.player();
    this.zombie = Optional.of(newZombie(started));
    this.nextSpawn = started;
  }

  public static Round tutorial(Moment now, Randomness randomness) {
    return new Round(RoundRules.tutorial(), now, randomness);
  }

  public static Round arcade(Moment now, Randomness randomness) {
    return new Round(RoundRules.arcade(), now, randomness);
  }

  public Position playerPosition() {
    return player;
  }

  public List<SoundCue> advance(Moment now) {
    if (isOver()) {
      return List.of();
    }
    List<SoundCue> cues = new ArrayList<>(landBullets(now));
    if (isOver()) {
      return cues;
    }
    if (zombie.isEmpty() && now.hasReached(nextSpawn)) {
      zombie = Optional.of(newZombie(now));
    }
    zombie
        .flatMap(living -> living.closeInOn(player, now))
        .ifPresent(bite -> cues.addAll(suffer(bite, now)));
    if (isOver()) {
      return cues;
    }
    zombie.ifPresent(living -> cues.addAll(living.soundsDue(now, randomness)));
    return cues;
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
      case STARTED -> List.of(SoundCue.atListener(weapon.reloadSound()));
      case MAGAZINE_ALREADY_FULL -> List.of(SoundCue.atListener(weapon.emptySound()));
      case ALREADY_RELOADING, NOT_READY -> List.of();
    };
  }

  public List<SoundCue> switchWeapon(Moment now) {
    requireRunning();
    arsenal.switchWeapon(now);
    return List.of(SoundCue.atListener(Sound.WEAPON_SWITCH));
  }

  public PlayerStatus status(Moment now) {
    return new PlayerStatus(arsenal.status(now), health);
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
    return new RoundStatistics(
        ending, zombiesKilled, end.since(started), shotsFired, hits, headshots);
  }

  private List<SoundCue> suffer(Bite bite, Moment now) {
    health = health.afterBite();
    if (health.isDead()) {
      finish(now, RoundEnding.PLAYER_KILLED);
      bulletsInFlight.clear();
      return List.of(SoundCue.atListener(Sound.PLAYER_DEATH));
    }
    return List.of(
        SoundCue.at(Sound.ZOMBIE_BITE, bite.spot()), SoundCue.atListener(Sound.PLAYER_HURT));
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
      Bullet bullet = flying.next();
      Optional<Zombie> reachedTarget =
          zombie.filter(target -> bullet.hasArrivedAt(target.position(), now));
      if (reachedTarget.isPresent()) {
        cues.addAll(strike(reachedTarget.get(), bullet, flying, now));
      } else {
        cues.addAll(flyOn(bullet, flying, now));
      }
    }
    if (isOver()) {
      bulletsInFlight.clear();
    }
    return cues;
  }

  private List<SoundCue> strike(
      Zombie target, Bullet bullet, ListIterator<Bullet> flying, Moment now) {
    ShotOutcome outcome = bullet.outcomeAgainst(target.position());
    if (!outcome.isHit()) {
      Bullet missed = bullet.passedTarget();
      flying.set(missed);
      return flyOn(missed, flying, now);
    }
    target.take(outcome, bullet.weapon().damage());
    count(outcome);
    List<SoundCue> cues = new ArrayList<>();
    cues.add(SoundCue.at(impactOf(outcome), target.position()));
    if (target.isDead()) {
      cues.add(SoundCue.at(Sound.ZOMBIE_DEATH, target.position()));
      bury(now);
    }
    if (bullet.piercesTargets()) {
      Bullet flyingOn = bullet.afterStrike();
      flying.set(flyingOn);
      cues.addAll(flyOn(flyingOn, flying, now));
    } else {
      flying.remove();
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

  private void bury(Moment now) {
    zombie = Optional.empty();
    zombiesKilled++;
    if (rules.isClearedAfter(zombiesKilled)) {
      finish(now, RoundEnding.CLEARED);
    } else {
      nextSpawn =
          now.plus(randomness.durationBetween(rules.shortestRespawn(), rules.longestRespawn()));
    }
  }

  private Zombie newZombie(Moment now) {
    return Zombie.appear(rules.zombieSpawn(), rules.zombieKind(), now, randomness);
  }

  private void requireRunning() {
    if (isOver()) {
      throw new IllegalStateException("the round is over");
    }
  }
}
