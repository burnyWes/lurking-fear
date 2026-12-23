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
  private final Pistol pistol = new Pistol();
  private final List<Bullet> bulletsInFlight = new ArrayList<>();
  private Optional<Zombie> zombie;
  private Moment nextSpawn;
  private Optional<Moment> finished = Optional.empty();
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
    zombie.ifPresent(living -> {
      living.closeInOn(player, now);
      cues.addAll(living.soundsDue(now, randomness));
    });
    return cues;
  }

  public List<SoundCue> shoot(Angle aim, Moment now) {
    requireRunning();
    return switch (pistol.pullTrigger(now)) {
      case FIRED -> fire(aim, now);
      case CLICKED_EMPTY -> List.of(SoundCue.atListener(Sound.PISTOL_EMPTY));
      case BLOCKED_BY_RELOAD -> List.of();
    };
  }

  public List<SoundCue> reload(Moment now) {
    requireRunning();
    return switch (pistol.reload(now)) {
      case STARTED -> List.of(SoundCue.atListener(Sound.PISTOL_RELOAD));
      case MAGAZINE_ALREADY_FULL -> List.of(SoundCue.atListener(Sound.PISTOL_EMPTY));
      case ALREADY_RELOADING -> List.of();
    };
  }

  public boolean isOver() {
    return finished.isPresent();
  }

  public RoundStatistics statistics() {
    Moment end =
        finished.orElseThrow(() -> new IllegalStateException("the round is still running"));
    return new RoundStatistics(zombiesKilled, end.since(started), shotsFired, hits, headshots);
  }

  private List<SoundCue> fire(Angle aim, Moment now) {
    shotsFired++;
    bulletsInFlight.add(
        new Bullet(
            player, aim, now, pistol.muzzleVelocity(), rules.arena().wallHitFrom(player, aim)));
    return List.of(SoundCue.atListener(Sound.PISTOL_SHOT));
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
    flying.remove();
    target.take(outcome);
    count(outcome);
    List<SoundCue> cues = new ArrayList<>();
    cues.add(SoundCue.at(impactOf(outcome), target.position()));
    if (target.isDead()) {
      cues.add(SoundCue.at(Sound.ZOMBIE_DEATH, target.position()));
      bury(now);
    }
    return cues;
  }

  private static List<SoundCue> flyOn(Bullet bullet, ListIterator<Bullet> flying, Moment now) {
    if (!bullet.hasReachedWall(now)) {
      return List.of();
    }
    flying.remove();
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
      finished = Optional.of(now);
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
