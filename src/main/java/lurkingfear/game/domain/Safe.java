package lurkingfear.game.domain;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public final class Safe {

  private static final double FINGER_DEGREES_PER_NUMBER = 6;
  private static final double MEASURING_TOLERANCE_DEGREES = 1e-9;
  private static final Milliseconds RESTING_TIME_TO_OPEN = new Milliseconds(1000);
  private static final int NOT_TURNING = 0;

  private final Combination combination;
  private final List<DialNumber> setNumbers = new ArrayList<>();
  private DialNumber dial = DialNumber.ZERO;
  private int direction = NOT_TURNING;
  private double leftoverDegrees;
  private Optional<Moment> lastMove = Optional.empty();
  private boolean open;

  public Safe(Combination combination) {
    this.combination = combination;
  }

  public static Safe rolled(Randomness randomness) {
    return new Safe(Combination.rolled(randomness));
  }

  public List<SoundCue> turn(Angle by, Moment now) {
    if (open) {
      return List.of();
    }
    leftoverDegrees += by.degrees();
    int wholeNumbers =
        (int)
            ((leftoverDegrees + Math.copySign(MEASURING_TOLERANCE_DEGREES, leftoverDegrees))
                / FINGER_DEGREES_PER_NUMBER);
    leftoverDegrees -= wholeNumbers * FINGER_DEGREES_PER_NUMBER;
    int sign = Integer.signum(wholeNumbers);
    List<SoundCue> cues = new ArrayList<>();
    for (int count = 0; count < Math.abs(wholeNumbers); count++) {
      int setBefore = setNumbers.size();
      cues.add(step(sign));
      lastMove = Optional.of(now);
      if (open || setNumbers.size() < setBefore) {
        break;
      }
    }
    return cues;
  }

  public List<SoundCue> rest(Moment now) {
    boolean restedLongEnough =
        lastMove.filter(moved -> now.hasReached(moved.plus(RESTING_TIME_TO_OPEN))).isPresent();
    if (open || !restedLongEnough || !isLastNumberWanted() || !isWanted(dial)) {
      return List.of();
    }
    return List.of(SoundCue.atListener(set(dial)));
  }

  public void leave() {
    if (!open) {
      resetDial();
    }
  }

  public boolean isOpen() {
    return open;
  }

  public int locked() {
    return setNumbers.size();
  }

  public Angle mark() {
    return dial.mark();
  }

  DialNumber dial() {
    return dial;
  }

  private SoundCue step(int sign) {
    boolean turnsBack = direction != NOT_TURNING && sign != direction;
    DialNumber turningPoint = dial;
    direction = sign;
    dial = dial.plus(sign);
    if (turnsBack) {
      return SoundCue.atListener(set(turningPoint));
    }
    return SoundCue.atListener(isWanted(dial) ? Sound.SAFE_CLUNK : Sound.SAFE_TICK);
  }

  private boolean isLastNumberWanted() {
    return setNumbers.size() == Combination.LENGTH - 1;
  }

  private boolean isWanted(DialNumber number) {
    return combination.at(setNumbers.size()).equals(number);
  }

  private Sound set(DialNumber chosen) {
    setNumbers.add(chosen);
    if (setNumbers.size() < Combination.LENGTH) {
      return Sound.SAFE_LOCK;
    }
    if (setNumbers.equals(combination.numbers())) {
      open = true;
      return Sound.SAFE_OPEN;
    }
    resetDial();
    return Sound.SAFE_RATTLE;
  }

  private void resetDial() {
    dial = DialNumber.ZERO;
    setNumbers.clear();
    direction = NOT_TURNING;
    leftoverDegrees = 0;
    lastMove = Optional.empty();
  }
}
