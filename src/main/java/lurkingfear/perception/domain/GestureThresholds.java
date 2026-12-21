package lurkingfear.perception.domain;

public record GestureThresholds(
    Distance tapTravelLimit,
    Milliseconds tapDurationLimit,
    Distance swipeMinimumTravel,
    Milliseconds swipeDurationLimit,
    double axisDominance) {

  public GestureThresholds {
    if (swipeMinimumTravel.isAtMost(tapTravelLimit)) {
      throw new IllegalArgumentException("a swipe must travel further than a tap");
    }
    if (axisDominance < 1) {
      throw new IllegalArgumentException("the swipe axis must dominate the other axis");
    }
  }

  public static GestureThresholds standard() {
    return new GestureThresholds(
        new Distance(20), new Milliseconds(400), new Distance(60), new Milliseconds(1000), 2);
  }
}
