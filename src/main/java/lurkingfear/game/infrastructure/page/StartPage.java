package lurkingfear.game.infrastructure.page;

import lurkingfear.game.infrastructure.sensor.OrientationPermission;
import lurkingfear.game.infrastructure.sensor.OrientationPermission.Outcome;
import org.teavm.jso.dom.html.HTMLDocument;
import org.teavm.jso.dom.html.HTMLElement;

public final class StartPage {

  private final HTMLElement startButton;
  private final FailureReport failures;

  private StartPage(HTMLElement startButton, FailureReport failures) {
    this.startButton = startButton;
    this.failures = failures;
  }

  public static StartPage current(FailureReport failures) {
    return new StartPage(HTMLDocument.current().getElementById("start"), failures);
  }

  public void onStart(Runnable start, Runnable onOrientationGranted) {
    startButton.onClick(click -> {
      try {
        start.run();
        OrientationPermission.request(outcome -> reportOrientation(outcome, onOrientationGranted));
      } catch (RuntimeException failure) {
        failures.report(failure.getMessage());
      }
    });
  }

  public void onStartWithoutOrientation(Runnable start) {
    startButton.onClick(click -> {
      try {
        start.run();
      } catch (RuntimeException failure) {
        failures.report(failure.getMessage());
      }
    });
  }

  private void reportOrientation(Outcome outcome, Runnable onOrientationGranted) {
    switch (outcome) {
      case GRANTED -> onOrientationGranted.run();
      case DENIED -> failures.report("Lagesensor nicht freigegeben");
      case UNAVAILABLE -> failures.report("Dieses Gerät hat keinen Lagesensor");
    }
  }
}
