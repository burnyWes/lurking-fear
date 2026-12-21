package lurkingfear.perception.infrastructure.page;

import lurkingfear.perception.infrastructure.sensor.OrientationPermission;
import lurkingfear.perception.infrastructure.sensor.OrientationPermission.Outcome;
import org.teavm.jso.dom.html.HTMLDocument;
import org.teavm.jso.dom.html.HTMLElement;

public final class StartPage {

  private final HTMLElement startButton;
  private final HTMLElement status;

  private StartPage(HTMLElement startButton, HTMLElement status) {
    this.startButton = startButton;
    this.status = status;
  }

  public static StartPage current() {
    HTMLDocument document = HTMLDocument.current();
    return new StartPage(document.getElementById("start"), document.getElementById("status"));
  }

  public void onStart(Runnable playStartSound) {
    startButton.onClick(click -> {
      try {
        playStartSound.run();
        OrientationPermission.request(this::showOrientationOutcome);
      } catch (RuntimeException failure) {
        showError(failure);
      }
    });
  }

  private void showOrientationOutcome(Outcome outcome) {
    status.setInnerText(
        switch (outcome) {
          case GRANTED -> "Ton und Lagesensor sind freigegeben.";
          case DENIED -> "Fehler: Lagesensor nicht freigegeben.";
          case UNAVAILABLE -> "Fehler: Dieses Gerät hat keinen Lagesensor.";
        });
  }

  private void showError(RuntimeException failure) {
    status.setInnerText("Fehler: " + failure.getMessage());
  }
}
