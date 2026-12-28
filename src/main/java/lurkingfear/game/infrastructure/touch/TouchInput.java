package lurkingfear.game.infrastructure.touch;

import java.util.function.IntConsumer;
import lurkingfear.game.domain.ScreenSize;
import lurkingfear.game.domain.TouchSample;
import org.teavm.jso.JSBody;
import org.teavm.jso.browser.Window;
import org.teavm.jso.core.JSArrayReader;
import org.teavm.jso.dom.events.EventListener;
import org.teavm.jso.dom.events.EventTarget;
import org.teavm.jso.dom.events.Touch;
import org.teavm.jso.dom.events.TouchEvent;

public final class TouchInput {

  private final FingerListener onFingerDown;
  private final FingerListener onFingerUp;
  private final IntConsumer onFingerCancelled;

  private TouchInput(
      FingerListener onFingerDown, FingerListener onFingerUp, IntConsumer onFingerCancelled) {
    this.onFingerDown = onFingerDown;
    this.onFingerUp = onFingerUp;
    this.onFingerCancelled = onFingerCancelled;
  }

  public static void attach(
      EventTarget surface,
      FingerListener onFingerDown,
      FingerListener onFingerUp,
      IntConsumer onFingerCancelled) {
    TouchInput input = new TouchInput(onFingerDown, onFingerUp, onFingerCancelled);
    listenWithoutBrowserGestures(surface, "touchstart", input::touchStarted);
    listenWithoutBrowserGestures(surface, "touchmove", TouchEvent::preventDefault);
    listenWithoutBrowserGestures(surface, "touchend", input::touchEnded);
    listenWithoutBrowserGestures(surface, "touchcancel", input::touchCancelled);
  }

  private void touchStarted(TouchEvent event) {
    event.preventDefault();
    report(event.getChangedTouches(), onFingerDown);
  }

  private void touchEnded(TouchEvent event) {
    event.preventDefault();
    report(event.getChangedTouches(), onFingerUp);
  }

  private void touchCancelled(TouchEvent event) {
    JSArrayReader<Touch> cancelled = event.getChangedTouches();
    for (int index = 0; index < cancelled.getLength(); index++) {
      onFingerCancelled.accept(cancelled.get(index).getIdentifier());
    }
  }

  private static void report(JSArrayReader<Touch> changed, FingerListener listener) {
    ScreenSize screen = currentScreen();
    for (int index = 0; index < changed.getLength(); index++) {
      Touch touch = changed.get(index);
      listener.on(touch.getIdentifier(), sampleOf(touch), screen);
    }
  }

  private static TouchSample sampleOf(Touch touch) {
    return new TouchSample(touch.getClientX(), touch.getClientY(), System.currentTimeMillis());
  }

  private static ScreenSize currentScreen() {
    Window window = Window.current();
    return new ScreenSize(window.getInnerWidth(), window.getInnerHeight());
  }

  private static void listenWithoutBrowserGestures(
      EventTarget target, String type, EventListener<TouchEvent> listener) {
    addNonPassiveListener(target, type, listener);
  }

  @JSBody(
      params = {"target", "type", "listener"},
      script = "target.addEventListener(type, listener, { passive: false });")
  private static native void addNonPassiveListener(
      EventTarget target, String type, EventListener<TouchEvent> listener);
}
