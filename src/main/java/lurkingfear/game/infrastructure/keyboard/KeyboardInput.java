package lurkingfear.game.infrastructure.keyboard;

import java.util.function.BiConsumer;
import java.util.function.Consumer;
import lurkingfear.game.domain.Key;
import org.teavm.jso.JSBody;
import org.teavm.jso.browser.Window;
import org.teavm.jso.dom.events.KeyboardEvent;

public final class KeyboardInput {

  private KeyboardInput() {}

  public static void attach(
      BiConsumer<Key, Boolean> onPressed, Consumer<Key> onReleased, Runnable onAllReleased) {
    releaseFocusedElement();
    Window window = Window.current();
    window.addEventListener(
        "keydown",
        (KeyboardEvent event) -> {
          if (isBrowserShortcut(event)) {
            return;
          }
          KeyCodes.keyOf(event.getCode())
              .ifPresent(key -> {
                event.preventDefault();
                onPressed.accept(key, event.isRepeat());
              });
        });
    window.addEventListener(
        "keyup", (KeyboardEvent event) -> KeyCodes.keyOf(event.getCode()).ifPresent(onReleased));
    window.addEventListener("blur", event -> onAllReleased.run());
  }

  private static boolean isBrowserShortcut(KeyboardEvent event) {
    return event.isCtrlKey() || event.isAltKey() || event.isMetaKey();
  }

  @JSBody(script = "if (document.activeElement) { document.activeElement.blur(); }")
  private static native void releaseFocusedElement();
}
