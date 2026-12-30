package lurkingfear.game.infrastructure.touch;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.IntConsumer;
import java.util.function.Supplier;
import lurkingfear.game.domain.ScreenArea;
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
  private final FingerListener onFingerMoved;
  private final FingerListener onFingerUp;
  private final IntConsumer onFingerCancelled;
  private final Supplier<Optional<ScreenArea>> mapFrame;
  private final Set<Integer> fingersDown = new HashSet<>();

  private TouchInput(
      FingerListener onFingerDown,
      FingerListener onFingerMoved,
      FingerListener onFingerUp,
      IntConsumer onFingerCancelled,
      Supplier<Optional<ScreenArea>> mapFrame) {
    this.onFingerDown = onFingerDown;
    this.onFingerMoved = onFingerMoved;
    this.onFingerUp = onFingerUp;
    this.onFingerCancelled = onFingerCancelled;
    this.mapFrame = mapFrame;
  }

  public static void attach(
      EventTarget surface,
      FingerListener onFingerDown,
      FingerListener onFingerMoved,
      FingerListener onFingerUp,
      IntConsumer onFingerCancelled,
      Supplier<Optional<ScreenArea>> mapFrame) {
    TouchInput input =
        new TouchInput(onFingerDown, onFingerMoved, onFingerUp, onFingerCancelled, mapFrame);
    listenWithoutBrowserGestures(surface, "touchstart", input::touchStarted);
    listenWithoutBrowserGestures(surface, "touchmove", input::touchMoved);
    listenWithoutBrowserGestures(surface, "touchend", input::touchEnded);
    listenWithoutBrowserGestures(surface, "touchcancel", input::touchCancelled);
  }

  private void touchStarted(TouchEvent event) {
    event.preventDefault();
    cancelFingersNoLongerOnTheScreen(event.getTouches());
    JSArrayReader<Touch> landed = event.getChangedTouches();
    for (int index = 0; index < landed.getLength(); index++) {
      fingersDown.add(landed.get(index).getIdentifier());
    }
    report(landed, onFingerDown);
  }

  private void cancelFingersNoLongerOnTheScreen(JSArrayReader<Touch> onTheScreen) {
    Set<Integer> stillDown = new HashSet<>();
    for (int index = 0; index < onTheScreen.getLength(); index++) {
      stillDown.add(onTheScreen.get(index).getIdentifier());
    }
    List<Integer> lost = fingersDown.stream().filter(id -> !stillDown.contains(id)).toList();
    lost.forEach(id -> {
      fingersDown.remove(id);
      onFingerCancelled.accept(id);
    });
  }

  private void touchMoved(TouchEvent event) {
    event.preventDefault();
    report(event.getChangedTouches(), onFingerMoved);
  }

  private void touchEnded(TouchEvent event) {
    event.preventDefault();
    forget(event.getChangedTouches());
    report(event.getChangedTouches(), onFingerUp);
  }

  private void forget(JSArrayReader<Touch> lifted) {
    for (int index = 0; index < lifted.getLength(); index++) {
      fingersDown.remove(lifted.get(index).getIdentifier());
    }
  }

  private void touchCancelled(TouchEvent event) {
    JSArrayReader<Touch> cancelled = event.getChangedTouches();
    forget(cancelled);
    for (int index = 0; index < cancelled.getLength(); index++) {
      onFingerCancelled.accept(cancelled.get(index).getIdentifier());
    }
  }

  private void report(JSArrayReader<Touch> changed, FingerListener listener) {
    ScreenSize screen = currentScreen();
    for (int index = 0; index < changed.getLength(); index++) {
      Touch touch = changed.get(index);
      listener.on(touch.getIdentifier(), sampleOf(touch), screen);
    }
  }

  private static TouchSample sampleOf(Touch touch) {
    return new TouchSample(touch.getClientX(), touch.getClientY(), System.currentTimeMillis());
  }

  private ScreenSize currentScreen() {
    Window window = Window.current();
    return new ScreenSize(window.getInnerWidth(), window.getInnerHeight(), mapFrame.get());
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
