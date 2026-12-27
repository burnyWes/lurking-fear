package lurkingfear.game.infrastructure.touch;

import java.util.function.BiConsumer;
import lurkingfear.game.domain.ScreenSize;
import lurkingfear.game.domain.TouchSample;
import lurkingfear.game.domain.TouchTrace;
import org.teavm.jso.JSBody;
import org.teavm.jso.browser.Window;
import org.teavm.jso.dom.events.EventListener;
import org.teavm.jso.dom.events.EventTarget;
import org.teavm.jso.dom.events.Touch;
import org.teavm.jso.dom.events.TouchEvent;

public final class TouchInput {

  private static final int NO_TOUCH = -1;

  private final BiConsumer<TouchSample, ScreenSize> onPress;
  private final BiConsumer<TouchTrace, ScreenSize> onTrace;
  private final Runnable onRelease;
  private int trackedTouch = NO_TOUCH;
  private TouchSample start;

  private TouchInput(
      BiConsumer<TouchSample, ScreenSize> onPress,
      BiConsumer<TouchTrace, ScreenSize> onTrace,
      Runnable onRelease) {
    this.onPress = onPress;
    this.onTrace = onTrace;
    this.onRelease = onRelease;
  }

  public static void attach(
      EventTarget surface,
      BiConsumer<TouchSample, ScreenSize> onPress,
      BiConsumer<TouchTrace, ScreenSize> onTrace,
      Runnable onRelease) {
    TouchInput input = new TouchInput(onPress, onTrace, onRelease);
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
    onPress.accept(start, currentScreen());
  }

  private void touchEnded(TouchEvent event) {
    event.preventDefault();
    for (int index = 0; index < event.getChangedTouches().getLength(); index++) {
      Touch touch = event.getChangedTouches().get(index);
      if (touch.getIdentifier() == trackedTouch) {
        trackedTouch = NO_TOUCH;
        onTrace.accept(new TouchTrace(start, sampleOf(touch)), currentScreen());
        onRelease.run();
        return;
      }
    }
  }

  private void touchCancelled(TouchEvent event) {
    if (trackedTouch == NO_TOUCH) {
      return;
    }
    trackedTouch = NO_TOUCH;
    onRelease.run();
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
