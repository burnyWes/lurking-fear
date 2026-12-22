package lurkingfear.perception.domain;

public record DirectionGuess(Angle target, Angle answer) {

  public Angle deviation() {
    return answer.minus(target);
  }

  public boolean isFrontBackConfusion() {
    return answer.minus(target.mirroredFrontToBack()).magnitude() < deviation().magnitude();
  }
}
