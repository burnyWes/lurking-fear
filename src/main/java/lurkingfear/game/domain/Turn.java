package lurkingfear.game.domain;

public enum Turn {
  LEFT,
  RIGHT;

  static Turn towards(Angle offset) {
    return offset.degrees() > 0 ? RIGHT : LEFT;
  }
}
