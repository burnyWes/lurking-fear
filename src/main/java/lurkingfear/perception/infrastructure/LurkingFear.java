package lurkingfear.perception.infrastructure;

import lurkingfear.perception.application.GestureCheck;
import lurkingfear.perception.domain.Speaker;
import lurkingfear.perception.infrastructure.audio.SpatialNoise;
import lurkingfear.perception.infrastructure.page.MeasurementSurface;
import lurkingfear.perception.infrastructure.page.StartPage;
import lurkingfear.perception.infrastructure.speech.SpeechSynthesisSpeaker;
import lurkingfear.perception.infrastructure.touch.TouchInput;

public final class LurkingFear {

  private LurkingFear() {}

  public static void main(String[] args) {
    MeasurementSurface surface = MeasurementSurface.current();
    SpeechSynthesisSpeaker speech = new SpeechSynthesisSpeaker();
    Speaker speaker =
        announcement -> {
          surface.show(announcement);
          speech.say(announcement);
        };
    SpatialNoise noise = new SpatialNoise();
    GestureCheck gestureCheck = new GestureCheck(speaker);

    StartPage.current(speaker)
        .onStart(() -> {
          surface.replaceIntro();
          noise.playBurstFromFront();
          gestureCheck.begin();
          TouchInput.attach(surface.touchArea(), gestureCheck::onTouch);
        });
  }
}
