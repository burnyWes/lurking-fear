package lurkingfear.game.infrastructure.browser;

import lurkingfear.game.domain.Haptics;
import lurkingfear.game.domain.Milliseconds;
import lurkingfear.game.domain.Vibration;
import org.teavm.jso.JSBody;

public final class NavigatorVibration implements Haptics {

  @Override
  public void vibrate(Vibration vibration) {
    vibrate(vibration.pattern().stream().mapToInt(NavigatorVibration::asInt).toArray());
  }

  private static int asInt(Milliseconds duration) {
    return Math.toIntExact(duration.value());
  }

  @JSBody(
      params = {"pattern"},
      script = "if (typeof navigator.vibrate === 'function') { navigator.vibrate(pattern); }")
  private static native void vibrate(int[] pattern);
}
