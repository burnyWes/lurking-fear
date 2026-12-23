package lurkingfear.game.domain;

import java.util.ArrayList;
import java.util.List;

public final class Zombie {

  private static final Milliseconds SHORTEST_STEP = new Milliseconds(800);
  private static final Milliseconds LONGEST_STEP = new Milliseconds(1200);
  private static final Milliseconds SHORTEST_MOAN_PAUSE = new Milliseconds(2000);
  private static final Milliseconds LONGEST_MOAN_PAUSE = new Milliseconds(5000);

  private final Position position;
  private int lifePoints;
  private Moment nextMoan;
  private Moment nextStep;
  private Sound nextShuffle = Sound.ZOMBIE_SHUFFLE_1;

  private Zombie(Position position, int lifePoints, Moment appeared) {
    this.position = position;
    this.lifePoints = lifePoints;
    this.nextMoan = appeared;
    this.nextStep = appeared;
  }

  public static Zombie appear(Position spot, ZombieKind kind, Moment now, Randomness randomness) {
    return new Zombie(spot, kind.lifePoints(randomness), now);
  }

  public Position position() {
    return position;
  }

  public void take(ShotOutcome outcome) {
    if (isDead()) {
      throw new IllegalStateException("a dead zombie cannot be shot");
    }
    switch (outcome) {
      case MISS -> {}
      case HIT -> lifePoints--;
      case CRITICAL -> lifePoints = 0;
    }
  }

  public boolean isDead() {
    return lifePoints == 0;
  }

  public List<SoundCue> soundsDue(Moment now, Randomness randomness) {
    List<SoundCue> due = new ArrayList<>();
    if (isDead()) {
      return due;
    }
    if (now.hasReached(nextMoan)) {
      due.add(SoundCue.at(randomness.oneOf(Sound.ZOMBIE_MOANS), position));
      nextMoan = now.plus(randomness.durationBetween(SHORTEST_MOAN_PAUSE, LONGEST_MOAN_PAUSE));
    }
    if (now.hasReached(nextStep)) {
      due.add(SoundCue.at(nextShuffle, position));
      nextShuffle =
          nextShuffle == Sound.ZOMBIE_SHUFFLE_1 ? Sound.ZOMBIE_SHUFFLE_2 : Sound.ZOMBIE_SHUFFLE_1;
      nextStep = now.plus(randomness.durationBetween(SHORTEST_STEP, LONGEST_STEP));
    }
    return due;
  }
}
