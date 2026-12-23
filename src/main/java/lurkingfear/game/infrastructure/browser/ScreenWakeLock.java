package lurkingfear.game.infrastructure.browser;

import org.teavm.jso.JSBody;

public final class ScreenWakeLock {

  private ScreenWakeLock() {}

  public static void keepAwake() {
    if (isSupported()) {
      requestIgnoringRefusal();
    }
  }

  @JSBody(script = "return 'wakeLock' in navigator;")
  private static native boolean isSupported();

  @JSBody(script = "navigator.wakeLock.request('screen').catch(function () {});")
  private static native void requestIgnoringRefusal();
}
