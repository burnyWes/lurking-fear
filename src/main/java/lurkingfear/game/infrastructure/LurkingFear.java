package lurkingfear.game.infrastructure;

import lurkingfear.game.application.PlayGame;
import lurkingfear.game.domain.Speaker;
import lurkingfear.game.infrastructure.audio.WebAudioSoundStage;
import lurkingfear.game.infrastructure.browser.FrameLoop;
import lurkingfear.game.infrastructure.page.FailureReport;
import lurkingfear.game.infrastructure.page.GameSurface;
import lurkingfear.game.infrastructure.page.StartPage;
import lurkingfear.game.infrastructure.page.UpdateNotice;
import lurkingfear.game.infrastructure.random.JavaRandomness;
import lurkingfear.game.infrastructure.sensor.DeviceOrientationHeading;
import lurkingfear.game.infrastructure.speech.SpeechSynthesisSpeaker;
import lurkingfear.game.infrastructure.time.SystemClock;
import lurkingfear.game.infrastructure.touch.TouchInput;

public final class LurkingFear {

  private LurkingFear() {}

  public static void main(String[] args) {
    UpdateNotice.current().watch();
    GameSurface surface = GameSurface.current();
    SpeechSynthesisSpeaker speech = new SpeechSynthesisSpeaker();
    Speaker speaker =
        announcement -> {
          surface.show(announcement);
          speech.say(announcement);
        };
    FailureReport failures = new FailureReport(speaker);
    WebAudioSoundStage stage = new WebAudioSoundStage();
    DeviceOrientationHeading heading = new DeviceOrientationHeading();
    PlayGame game = new PlayGame(speaker, stage, heading, new SystemClock(), new JavaRandomness());

    StartPage.current(failures)
        .onStart(
            () -> {
              surface.replaceIntro();
              stage.wakeAndLoad(failures::report);
              game.begin();
              TouchInput.attach(surface.touchArea(), failures.guarding(game::onTouch));
              FrameLoop.start(failures.guardingEachFrame(game::onFrame));
            },
            heading::startListening);
  }
}
