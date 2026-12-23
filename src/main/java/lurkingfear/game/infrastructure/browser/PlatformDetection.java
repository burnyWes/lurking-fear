package lurkingfear.game.infrastructure.browser;

import lurkingfear.game.domain.DevicePlatform;
import org.teavm.jso.JSBody;

public final class PlatformDetection {

  private PlatformDetection() {}

  public static DevicePlatform current() {
    return isAndroid() ? DevicePlatform.ANDROID : DevicePlatform.IPHONE;
  }

  @JSBody(script = "return navigator.userAgent.indexOf('Android') !== -1;")
  private static native boolean isAndroid();
}
