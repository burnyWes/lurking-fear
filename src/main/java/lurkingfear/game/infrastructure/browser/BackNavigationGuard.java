package lurkingfear.game.infrastructure.browser;

import org.teavm.jso.JSBody;
import org.teavm.jso.browser.Window;
import org.teavm.jso.dom.events.EventTarget;

public final class BackNavigationGuard {

  private boolean guardEntryConsumed;

  private BackNavigationGuard() {}

  public static void arm(EventTarget surface) {
    BackNavigationGuard guard = new BackNavigationGuard();
    pushGuardEntry();
    Window.current().addEventListener("popstate", event -> guard.guardEntryConsumed = true);
    surface.addEventListener("touchend", event -> guard.renewConsumedEntry());
  }

  // Chrome skips history entries created without user activation when going back, so a
  // consumed entry is only renewed on the next touch:
  // https://developer.chrome.com/blog/history-api-intervention
  private void renewConsumedEntry() {
    if (guardEntryConsumed) {
      guardEntryConsumed = false;
      pushGuardEntry();
    }
  }

  @JSBody(script = "history.pushState({ lurkingFearGuard: true }, '');")
  private static native void pushGuardEntry();
}
