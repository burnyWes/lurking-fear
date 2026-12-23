package lurkingfear.game.domain;

public enum DevicePlatform {
  IPHONE,
  ANDROID;

  public boolean canVibrate() {
    return this == ANDROID;
  }
}
