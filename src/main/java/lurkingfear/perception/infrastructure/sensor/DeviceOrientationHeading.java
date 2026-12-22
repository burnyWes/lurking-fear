package lurkingfear.perception.infrastructure.sensor;

import lurkingfear.perception.domain.Angle;
import lurkingfear.perception.domain.DeviceOrientation;
import lurkingfear.perception.domain.HeadingSource;
import org.teavm.jso.JSBody;
import org.teavm.jso.JSFunctor;
import org.teavm.jso.JSObject;

public final class DeviceOrientationHeading implements HeadingSource {

  private DeviceOrientation latest;
  private boolean listening;

  public void startListening() {
    if (!listening) {
      listening = true;
      onOrientation((alpha, beta, gamma) -> latest = new DeviceOrientation(alpha, beta, gamma));
    }
  }

  @Override
  public Angle currentFacing() {
    if (latest == null) {
      throw new IllegalStateException("Lagesensor liefert keine Daten");
    }
    return latest.facing();
  }

  @JSFunctor
  private interface OrientationCallback extends JSObject {
    void accept(double alpha, double beta, double gamma);
  }

  @JSBody(
      params = {"onReading"},
      script =
          """
          window.addEventListener('deviceorientation', function (event) {
            if (event.alpha !== null && event.beta !== null && event.gamma !== null) {
              onReading(event.alpha, event.beta, event.gamma);
            }
          });
          """)
  private static native void onOrientation(OrientationCallback onReading);
}
