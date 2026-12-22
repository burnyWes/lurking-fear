package lurkingfear.perception.infrastructure;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import lurkingfear.perception.application.AimTest;
import lurkingfear.perception.application.DirectionTest;
import lurkingfear.perception.application.GestureCheck;
import lurkingfear.perception.application.MeasurementSession;
import lurkingfear.perception.domain.Angle;
import lurkingfear.perception.domain.Speaker;
import lurkingfear.perception.infrastructure.audio.SpatialNoise;
import lurkingfear.perception.infrastructure.browser.FrameLoop;
import lurkingfear.perception.infrastructure.page.FailureReport;
import lurkingfear.perception.infrastructure.page.MeasurementSurface;
import lurkingfear.perception.infrastructure.page.StartPage;
import lurkingfear.perception.infrastructure.page.UpdateNotice;
import lurkingfear.perception.infrastructure.sensor.DeviceOrientationHeading;
import lurkingfear.perception.infrastructure.speech.SpeechSynthesisSpeaker;
import lurkingfear.perception.infrastructure.touch.TouchInput;

public final class LurkingFear {

  private LurkingFear() {}

  public static void main(String[] args) {
    UpdateNotice.current().watch();
    MeasurementSurface surface = MeasurementSurface.current();
    SpeechSynthesisSpeaker speech = new SpeechSynthesisSpeaker();
    Speaker speaker =
        announcement -> {
          surface.show(announcement);
          speech.say(announcement);
        };
    FailureReport failures = new FailureReport(speaker);
    SpatialNoise sound = new SpatialNoise();
    DeviceOrientationHeading heading = new DeviceOrientationHeading();
    MeasurementSession session =
        new MeasurementSession(
            new GestureCheck(speaker),
            speaker,
            List.of(
                new DirectionTest(speaker, sound, heading, LurkingFear::shuffled),
                new AimTest(speaker, sound, heading)));

    StartPage.current(failures)
        .onStart(
            sessionType -> {
              sound.useSession(sessionType);
              surface.replaceIntro();
              sound.playBurstFromFront();
              session.begin();
              TouchInput.attach(
                  surface.touchArea(),
                  failures.guarding((trace, screen) -> {
                    sound.wake();
                    session.onTouch(trace, screen);
                  }));
              FrameLoop.start(
                  failures.guardingEachFrame(() -> {
                    surface.showAudioState(sound.state());
                    session.onFrame();
                  }));
            },
            heading::startListening);
  }

  private static List<Angle> shuffled(List<Angle> directions) {
    List<Angle> order = new ArrayList<>(directions);
    Collections.shuffle(order);
    return order;
  }
}
