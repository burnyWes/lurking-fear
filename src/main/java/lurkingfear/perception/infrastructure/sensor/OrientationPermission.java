package lurkingfear.perception.infrastructure.sensor;

import java.util.function.Consumer;
import org.teavm.jso.JSBody;
import org.teavm.jso.JSFunctor;
import org.teavm.jso.JSObject;

public final class OrientationPermission {

  public enum Outcome {
    GRANTED,
    DENIED,
    UNAVAILABLE
  }

  private OrientationPermission() {}

  public static void request(Consumer<Outcome> onOutcome) {
    requestState(state -> onOutcome.accept(outcomeOf(state)));
  }

  private static Outcome outcomeOf(String state) {
    return switch (state) {
      case "granted" -> Outcome.GRANTED;
      case "unavailable" -> Outcome.UNAVAILABLE;
      default -> Outcome.DENIED;
    };
  }

  @JSFunctor
  private interface StateCallback extends JSObject {
    void accept(String state);
  }

  @JSBody(
      params = {"onState"},
      script =
          """
          if (typeof DeviceOrientationEvent === 'undefined') {
            onState('unavailable');
          } else if (typeof DeviceOrientationEvent.requestPermission !== 'function') {
            onState('granted');
          } else {
            DeviceOrientationEvent.requestPermission().then(
              function (state) { onState(state); },
              function () { onState('denied'); });
          }
          """)
  private static native void requestState(StateCallback onState);
}
