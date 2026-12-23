package lurkingfear.game.domain;

public enum Gesture {
  SWIPE_DOWN,
  SWIPE_RIGHT,
  SWIPE_LEFT,
  SWIPE_UP,
  TAP_TOP,
  TAP_BOTTOM;

  public boolean isTap() {
    return this == TAP_TOP || this == TAP_BOTTOM;
  }
}
