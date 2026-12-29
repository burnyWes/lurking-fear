package lurkingfear.game.infrastructure;

import lurkingfear.game.application.PlayGame;
import lurkingfear.game.domain.DevicePlatform;
import lurkingfear.game.infrastructure.audio.SharedAudioContext;
import lurkingfear.game.infrastructure.audio.WebAudioMusicPlayer;
import lurkingfear.game.infrastructure.audio.WebAudioSoundStage;
import lurkingfear.game.infrastructure.browser.BackNavigationGuard;
import lurkingfear.game.infrastructure.browser.FrameLoop;
import lurkingfear.game.infrastructure.browser.NavigatorVibration;
import lurkingfear.game.infrastructure.browser.PlatformDetection;
import lurkingfear.game.infrastructure.browser.ScreenWakeLock;
import lurkingfear.game.infrastructure.highscore.LocalStorageHighscoreStore;
import lurkingfear.game.infrastructure.keyboard.KeyboardInput;
import lurkingfear.game.infrastructure.page.FailureReport;
import lurkingfear.game.infrastructure.page.GameSurface;
import lurkingfear.game.infrastructure.page.PageColors;
import lurkingfear.game.infrastructure.page.PageDisplay;
import lurkingfear.game.infrastructure.page.PageEffects;
import lurkingfear.game.infrastructure.page.PageMood;
import lurkingfear.game.infrastructure.page.PageScreen;
import lurkingfear.game.infrastructure.page.PageVisibility;
import lurkingfear.game.infrastructure.page.ServiceWorkerUpdate;
import lurkingfear.game.infrastructure.page.ShownAndSpokenSpeaker;
import lurkingfear.game.infrastructure.page.StartPage;
import lurkingfear.game.infrastructure.random.JavaRandomness;
import lurkingfear.game.infrastructure.sensor.DeviceOrientationHeading;
import lurkingfear.game.infrastructure.settings.LocalStorageRandomSetupStore;
import lurkingfear.game.infrastructure.settings.LocalStorageSettingsStore;
import lurkingfear.game.infrastructure.speech.SpeechSynthesisSpeaker;
import lurkingfear.game.infrastructure.time.BrowserCalendar;
import lurkingfear.game.infrastructure.time.SystemClock;
import lurkingfear.game.infrastructure.touch.TouchInput;

public final class LurkingFear {

  private LurkingFear() {}

  public static void main(String[] args) {
    ServiceWorkerUpdate.current().watch();
    GameSurface surface = GameSurface.current();
    ShownAndSpokenSpeaker speaker =
        new ShownAndSpokenSpeaker(surface, new SpeechSynthesisSpeaker());
    FailureReport failures = new FailureReport(speaker);
    SharedAudioContext audio = new SharedAudioContext();
    WebAudioSoundStage stage = new WebAudioSoundStage(audio);
    WebAudioMusicPlayer music = new WebAudioMusicPlayer(audio, failures::report);
    DeviceOrientationHeading heading = new DeviceOrientationHeading();
    PageScreen screen = PageScreen.current();
    DevicePlatform platform = PlatformDetection.current();
    PlayGame game =
        new PlayGame(
            speaker,
            stage,
            new NavigatorVibration(),
            new PageDisplay(new PageColors(), new PageMood(), screen, PageEffects.current()),
            music,
            new LocalStorageSettingsStore(),
            new LocalStorageHighscoreStore(),
            new LocalStorageRandomSetupStore(),
            heading,
            new SystemClock(),
            new BrowserCalendar(),
            new JavaRandomness(),
            platform);

    Runnable start =
        () -> {
          surface.replaceIntro();
          stage.wakeAndLoad(failures::report);
          music.loadBufferedLoops();
          game.begin();
          ScreenWakeLock.keepAwake();
          if (platform.usesKeyboard()) {
            KeyboardInput.attach(
                failures.guarding(game::onKeyPressed),
                failures.guardingConsumer(game::onKeyReleased),
                failures.guarding(game::onKeysReleased));
          } else {
            BackNavigationGuard.arm(surface.touchArea());
            TouchInput.attach(
                surface.touchArea(),
                failures.guarding(game::onFingerDown),
                failures.guarding(game::onFingerMoved),
                failures.guarding(game::onFingerUp),
                failures.guarding(game::onFingerCancelled),
                screen::mapFrame);
          }
          FrameLoop.start(failures.guardingEachFrame(game::onFrame));
          PageVisibility.watch(
              failures.guarding(game::onHidden),
              failures.guarding(() -> {
                ScreenWakeLock.keepAwake();
                game.onVisible();
              }));
        };
    StartPage startPage = StartPage.current(failures);
    if (platform.usesKeyboard()) {
      startPage.onStartWithoutOrientation(start);
    } else {
      startPage.onStart(start, heading::startListening);
    }
  }
}
