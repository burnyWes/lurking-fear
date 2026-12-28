package lurkingfear.game.infrastructure.browser;

import lurkingfear.game.domain.DevicePlatform;
import org.teavm.jso.JSBody;

public final class PlatformDetection {

  private PlatformDetection() {}

  public static DevicePlatform current() {
    return of(userAgent(), maxTouchPoints());
  }

  // iPadOS Safari presents itself as a Macintosh and only its touch points give it away:
  // https://developer.apple.com/forums/thread/119186
  static DevicePlatform of(String userAgent, int maxTouchPoints) {
    if (userAgent.contains("Android")) {
      return DevicePlatform.ANDROID;
    }
    if (userAgent.contains("iPhone")
        || userAgent.contains("iPad")
        || (userAgent.contains("Macintosh") && maxTouchPoints > 1)) {
      return DevicePlatform.IPHONE;
    }
    return DevicePlatform.PC;
  }

  @JSBody(script = "return navigator.userAgent;")
  private static native String userAgent();

  @JSBody(script = "return navigator.maxTouchPoints || 0;")
  private static native int maxTouchPoints();
}
