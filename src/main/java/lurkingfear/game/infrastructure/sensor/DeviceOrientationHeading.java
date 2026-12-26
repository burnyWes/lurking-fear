package lurkingfear.game.infrastructure.sensor;

import lurkingfear.game.domain.Angle;
import lurkingfear.game.domain.DeviceOrientation;
import lurkingfear.game.domain.HeadingSource;
import org.teavm.jso.JSBody;
import org.teavm.jso.JSFunctor;
import org.teavm.jso.JSObject;

public final class DeviceOrientationHeading implements HeadingSource {

  private DeviceOrientation latest;
  private boolean relativeReadingReceived;
  private boolean listening;

  public void startListening() {
    if (!listening) {
      listening = true;
      onRelativeOrientation(this::acceptRelative);
      onAbsoluteOrientation(this::acceptAbsolute);
    }
  }

  @Override
  public Angle currentFacing() {
    if (latest == null) {
      throw new IllegalStateException(
          "Lagesensor liefert keine Daten. Bitte Bewegungssensoren für den Browser erlauben.");
    }
    return latest.facing();
  }

  private void acceptRelative(double alpha, double beta, double gamma) {
    relativeReadingReceived = true;
    latest = new DeviceOrientation(alpha, beta, gamma);
  }

  private void acceptAbsolute(double alpha, double beta, double gamma) {
    if (!relativeReadingReceived) {
      latest = new DeviceOrientation(alpha, beta, gamma);
    }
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
  private static native void onRelativeOrientation(OrientationCallback onReading);

  @JSBody(
      params = {"onReading"},
      script =
          """
          window.addEventListener('deviceorientationabsolute', function (event) {
            if (event.alpha !== null && event.beta !== null && event.gamma !== null) {
              onReading(event.alpha, event.beta, event.gamma);
            }
          });
          """)
  private static native void onAbsoluteOrientation(OrientationCallback onReading);
}
