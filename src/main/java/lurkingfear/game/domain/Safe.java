package lurkingfear.game.domain;

import java.util.ArrayList;
import java.util.List;

public final class Safe {

  private static final double FINGER_DEGREES_PER_NUMBER = 6;
  private static final double MEASURING_TOLERANCE_DEGREES = 1e-9;
  private static final int STEPS_BACK_TO_SET_A_NUMBER = 2;
  private static final int NOT_TURNING = 0;

  private final Combination combination;
  private final List<DialNumber> setNumbers = new ArrayList<>();
  private DialNumber dial = DialNumber.ZERO;
  private DialNumber turningPoint = DialNumber.ZERO;
  private int direction = NOT_TURNING;
  private int stepsBack;
  private double leftoverDegrees;
  private boolean open;

  public Safe(Combination combination) {
    this.combination = combination;
  }

  public static Safe rolled(Randomness randomness) {
    return new Safe(Combination.rolled(randomness));
  }

  public List<SoundCue> turn(Angle by) {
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
      cues.addAll(step(sign));
      if (open || setNumbers.size() < setBefore) {
        break;
      }
    }
    return cues;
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

  private List<SoundCue> step(int sign) {
    dial = dial.plus(sign);
    List<SoundCue> cues = new ArrayList<>();
    cues.add(SoundCue.atListener(isWanted(dial) ? Sound.SAFE_CLUNK : Sound.SAFE_TICK));
    if (direction == NOT_TURNING || sign == direction) {
      direction = sign;
      if (stepsBack > 0) {
        stepsBack--;
      } else {
        turningPoint = dial;
      }
      return cues;
    }
    stepsBack++;
    if (stepsBack >= STEPS_BACK_TO_SET_A_NUMBER) {
      DialNumber chosen = turningPoint;
      direction = NOT_TURNING;
      turningPoint = dial;
      stepsBack = 0;
      cues.add(SoundCue.atListener(set(chosen)));
    }
    return cues;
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
    turningPoint = DialNumber.ZERO;
    setNumbers.clear();
    direction = NOT_TURNING;
    stepsBack = 0;
    leftoverDegrees = 0;
  }
}
