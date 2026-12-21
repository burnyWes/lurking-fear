package lurkingfear.perception.infrastructure.touch;

import java.util.function.BiConsumer;
import lurkingfear.perception.domain.ScreenSize;
import lurkingfear.perception.domain.TouchSample;
import lurkingfear.perception.domain.TouchTrace;
import org.teavm.jso.JSBody;
import org.teavm.jso.browser.Window;
import org.teavm.jso.dom.events.EventListener;
import org.teavm.jso.dom.events.EventTarget;
import org.teavm.jso.dom.events.Touch;
import org.teavm.jso.dom.events.TouchEvent;

public final class TouchInput {

  private static final int NO_TOUCH = -1;

  private final BiConsumer<TouchTrace, ScreenSize> onTrace;
  private int trackedTouch = NO_TOUCH;
  private TouchSample start;

  private TouchInput(BiConsumer<TouchTrace, ScreenSize> onTrace) {
    this.onTrace = onTrace;
  }

  public static void attach(EventTarget surface, BiConsumer<TouchTrace, ScreenSize> onTrace) {
    TouchInput input = new TouchInput(onTrace);
    listenWithoutBrowserGestures(surface, "touchstart", input::touchStarted);
    listenWithoutBrowserGestures(surface, "touchmove", TouchEvent::preventDefault);
    listenWithoutBrowserGestures(surface, "touchend", input::touchEnded);
    listenWithoutBrowserGestures(surface, "touchcancel", input::touchCancelled);
  }

  private void touchStarted(TouchEvent event) {
    event.preventDefault();
    if (trackedTouch != NO_TOUCH) {
      return;
    }
    Touch touch = event.getChangedTouches().get(0);
    trackedTouch = touch.getIdentifier();
    start = sampleOf(touch);
  }

  private void touchEnded(TouchEvent event) {
    event.preventDefault();
    for (int index = 0; index < event.getChangedTouches().getLength(); index++) {
      Touch touch = event.getChangedTouches().get(index);
      if (touch.getIdentifier() == trackedTouch) {
        trackedTouch = NO_TOUCH;
        onTrace.accept(new TouchTrace(start, sampleOf(touch)), currentScreen());
        return;
      }
    }
  }

  private void touchCancelled(TouchEvent event) {
    trackedTouch = NO_TOUCH;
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
