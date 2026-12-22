package lurkingfear.perception.infrastructure.browser;

import org.teavm.jso.browser.Window;

public final class FrameLoop {

  private final Runnable step;

  private FrameLoop(Runnable step) {
    this.step = step;
  }

  public static void start(Runnable step) {
    new FrameLoop(step).scheduleNext();
  }

  private void scheduleNext() {
    Window.requestAnimationFrame(timestamp -> {
      step.run();
      scheduleNext();
    });
  }
}
