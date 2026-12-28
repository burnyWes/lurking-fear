package lurkingfear.game.domain;

public enum DevicePlatform {
  IPHONE,
  ANDROID,
  PC;

  public boolean canVibrate() {
    return this == ANDROID;
  }

  public boolean usesKeyboard() {
    return this == PC;
  }
}
