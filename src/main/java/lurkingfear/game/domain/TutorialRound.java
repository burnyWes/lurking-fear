package lurkingfear.game.domain;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public final class TutorialRound {

  private static final int ZOMBIES_TO_KILL = 5;
  private static final Milliseconds RESPAWN_DELAY = new Milliseconds(5000);
  private static final Milliseconds IMPACT_AFTER_SHOT = new Milliseconds(100);

  private final Randomness randomness;
  private final Moment started;
  private final Position player;
  private final Position zombieSpawn;
  private final Pistol pistol = new Pistol();
  private Optional<Zombie> zombie;
  private Moment nextSpawn;
  private Optional<Moment> finished = Optional.empty();
  private int zombiesKilled;
  private int shotsFired;
  private int hits;
  private int headshots;

  private TutorialRound(Arena arena, Moment started, Randomness randomness) {
    this.randomness = randomness;
    this.started = started;
    this.player = arena.centerOf(arena.bottomMiddle());
    this.zombieSpawn = arena.centerOf(arena.topMiddle());
    this.zombie = Optional.of(new Zombie(zombieSpawn, started));
    this.nextSpawn = started;
  }

  public static TutorialRound begin(Moment now, Randomness randomness) {
    return new TutorialRound(Arena.tutorial(), now, randomness);
  }

  public Position playerPosition() {
    return player;
  }

  public List<SoundCue> advance(Moment now) {
    if (isOver()) {
      return List.of();
    }
    if (zombie.isEmpty() && now.hasReached(nextSpawn)) {
      zombie = Optional.of(new Zombie(zombieSpawn, now));
    }
    return zombie.map(living -> living.soundsDue(now, randomness)).orElse(List.of());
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
    List<SoundCue> cues = new ArrayList<>();
    cues.add(SoundCue.atListener(Sound.PISTOL_SHOT));
    zombie.ifPresent(target -> cues.addAll(strike(target, aim, now)));
    return cues;
  }

  private List<SoundCue> strike(Zombie target, Angle aim, Moment now) {
    Angle aimError = aim.minus(player.bearingTo(target.position()));
    ShotOutcome outcome = ShotOutcome.judge(aimError, player.distanceTo(target.position()));
    target.take(outcome);
    count(outcome);
    if (!outcome.isHit()) {
      return List.of();
    }
    List<SoundCue> cues = new ArrayList<>();
    cues.add(impactAt(impactOf(outcome), target.position()));
    if (target.isDead()) {
      cues.add(impactAt(Sound.ZOMBIE_DEATH, target.position()));
      bury(now);
    }
    return cues;
  }

  private void count(ShotOutcome outcome) {
    if (outcome.isHit()) {
      hits++;
    }
    if (outcome == ShotOutcome.CRITICAL) {
      headshots++;
    }
  }

  private static SoundCue impactAt(Sound sound, Position position) {
    return SoundCue.at(sound, position).delayedBy(IMPACT_AFTER_SHOT);
  }

  private static Sound impactOf(ShotOutcome outcome) {
    return outcome == ShotOutcome.CRITICAL ? Sound.HEADSHOT : Sound.BODY_IMPACT;
  }

  private void bury(Moment now) {
    zombie = Optional.empty();
    zombiesKilled++;
    if (zombiesKilled == ZOMBIES_TO_KILL) {
      finished = Optional.of(now);
    } else {
      nextSpawn = now.plus(RESPAWN_DELAY);
    }
  }

  private void requireRunning() {
    if (isOver()) {
      throw new IllegalStateException("the round is over");
    }
  }
}
