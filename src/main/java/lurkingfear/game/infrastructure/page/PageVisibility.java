package lurkingfear.game.infrastructure.page;

import org.teavm.jso.JSBody;
import org.teavm.jso.dom.html.HTMLDocument;

public final class PageVisibility {

  private PageVisibility() {}

  public static void watch(Runnable onHidden, Runnable onVisible) {
    HTMLDocument.current()
        .addEventListener(
            "visibilitychange",
            event -> {
              if (isHidden()) {
                onHidden.run();
              } else {
                onVisible.run();
              }
            });
  }

  @JSBody(script = "return document.visibilityState === 'hidden';")
  private static native boolean isHidden();
}
