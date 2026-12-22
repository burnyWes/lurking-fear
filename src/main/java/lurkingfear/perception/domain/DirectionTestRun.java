package lurkingfear.perception.domain;

import java.util.ArrayList;
import java.util.List;

public final class DirectionTestRun {

  public static final List<Angle> EIGHT_DIRECTIONS =
      List.of(
          new Angle(0),
          new Angle(45),
          new Angle(90),
          new Angle(135),
          new Angle(180),
          new Angle(-135),
          new Angle(-90),
          new Angle(-45));

  private final List<Angle> targets;
  private final List<DirectionGuess> guesses = new ArrayList<>();

  public DirectionTestRun(List<Angle> targets) {
    if (targets.isEmpty()) {
      throw new IllegalArgumentException("a direction test needs targets");
    }
    this.targets = List.copyOf(targets);
  }

  public Angle currentTarget() {
    if (isFinished()) {
      throw new IllegalStateException("all targets have been answered");
    }
    return targets.get(guesses.size());
  }

  public DirectionGuess record(Angle answer) {
    DirectionGuess guess = new DirectionGuess(currentTarget(), answer);
    guesses.add(guess);
    return guess;
  }

  public boolean isFinished() {
    return guesses.size() == targets.size();
  }

  public DirectionTestResult result() {
    List<DirectionGuess> withoutConfusions =
        guesses.stream().filter(guess -> !guess.isFrontBackConfusion()).toList();
    return new DirectionTestResult(
        meanDeviation(guesses),
        meanDeviation(withoutConfusions),
        guesses.size() - withoutConfusions.size());
  }

  private static double meanDeviation(List<DirectionGuess> guesses) {
    return guesses.stream().mapToDouble(guess -> guess.deviation().magnitude()).average().orElse(0);
  }
}
