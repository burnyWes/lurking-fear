package lurkingfear.game.domain;

public record GestureThresholds(
    ScreenDistance tapTravelLimit,
    Milliseconds tapDurationLimit,
    ScreenDistance swipeMinimumTravel,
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
        new ScreenDistance(20),
        new Milliseconds(400),
        new ScreenDistance(60),
        new Milliseconds(1000),
        2);
  }
}
