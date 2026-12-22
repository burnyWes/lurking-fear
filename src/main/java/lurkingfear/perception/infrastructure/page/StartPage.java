package lurkingfear.perception.infrastructure.page;

import java.util.function.Consumer;
import lurkingfear.perception.infrastructure.audio.AudioSessionType;
import lurkingfear.perception.infrastructure.sensor.OrientationPermission;
import lurkingfear.perception.infrastructure.sensor.OrientationPermission.Outcome;
import org.teavm.jso.dom.html.HTMLDocument;
import org.teavm.jso.dom.html.HTMLElement;

public final class StartPage {

  private final HTMLElement mixedStartButton;
  private final HTMLElement silentSwitchStartButton;
  private final FailureReport failures;

  private StartPage(
      HTMLElement mixedStartButton, HTMLElement silentSwitchStartButton, FailureReport failures) {
    this.mixedStartButton = mixedStartButton;
    this.silentSwitchStartButton = silentSwitchStartButton;
    this.failures = failures;
  }

  public static StartPage current(FailureReport failures) {
    HTMLDocument document = HTMLDocument.current();
    return new StartPage(
        document.getElementById("start"),
        document.getElementById("start-ignoring-silent-switch"),
        failures);
  }

  public void onStart(Consumer<AudioSessionType> start, Runnable onOrientationGranted) {
    startOn(mixedStartButton, AudioSessionType.MIXED_WITH_SPEECH, start, onOrientationGranted);
    startOn(
        silentSwitchStartButton,
        AudioSessionType.IGNORING_SILENT_SWITCH,
        start,
        onOrientationGranted);
  }

  private void startOn(
      HTMLElement button,
      AudioSessionType sessionType,
      Consumer<AudioSessionType> start,
      Runnable onOrientationGranted) {
    button.onClick(click -> {
      try {
        start.accept(sessionType);
        OrientationPermission.request(outcome -> reportOrientation(outcome, onOrientationGranted));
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
