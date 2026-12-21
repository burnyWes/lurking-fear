package lurkingfear.perception.infrastructure.page;

import lurkingfear.perception.domain.Announcement;
import lurkingfear.perception.domain.Speaker;
import lurkingfear.perception.infrastructure.sensor.OrientationPermission;
import lurkingfear.perception.infrastructure.sensor.OrientationPermission.Outcome;
import org.teavm.jso.dom.html.HTMLDocument;
import org.teavm.jso.dom.html.HTMLElement;

public final class StartPage {

  private final HTMLElement startButton;
  private final Speaker speaker;

  private StartPage(HTMLElement startButton, Speaker speaker) {
    this.startButton = startButton;
    this.speaker = speaker;
  }

  public static StartPage current(Speaker speaker) {
    return new StartPage(HTMLDocument.current().getElementById("start"), speaker);
  }

  public void onStart(Runnable start) {
    startButton.onClick(click -> {
      try {
        start.run();
        OrientationPermission.request(this::reportMissingOrientation);
      } catch (RuntimeException failure) {
        reportFailure(failure.getMessage());
      }
    });
  }

  private void reportMissingOrientation(Outcome outcome) {
    switch (outcome) {
      case GRANTED -> {}
      case DENIED -> reportFailure("Lagesensor nicht freigegeben");
      case UNAVAILABLE -> reportFailure("Dieses Gerät hat keinen Lagesensor");
    }
  }

  private void reportFailure(String reason) {
    speaker.say(new Announcement("Fehler: " + reason));
  }
}
