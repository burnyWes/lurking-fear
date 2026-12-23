package lurkingfear.game.infrastructure.page;

import org.teavm.jso.JSBody;
import org.teavm.jso.JSFunctor;
import org.teavm.jso.JSObject;
import org.teavm.jso.browser.Window;
import org.teavm.jso.dom.html.HTMLDocument;
import org.teavm.jso.dom.html.HTMLElement;

public final class ServiceWorkerUpdate {

  private static final int CHECK_MILLIS = 30_000;
  private static final String LOCAL_VERSION = "lokal";
  private static final String ANNOUNCEMENT = "Neue Version verfügbar. Der Knopf dafür steht oben.";

  private final HTMLElement reloadButton;
  private final HTMLElement announcement;
  private final String loadedVersion;
  private boolean offered;

  private ServiceWorkerUpdate(
      HTMLElement reloadButton, HTMLElement announcement, String loadedVersion) {
    this.reloadButton = reloadButton;
    this.announcement = announcement;
    this.loadedVersion = loadedVersion;
  }

  public static ServiceWorkerUpdate current() {
    HTMLDocument document = HTMLDocument.current();
    return new ServiceWorkerUpdate(
        document.getElementById("update"),
        document.getElementById("update-announcement"),
        document.getDocumentElement().getAttribute("data-version"));
  }

  public void watch() {
    if (LOCAL_VERSION.equals(loadedVersion) || !isSupported()) {
      return;
    }
    reloadButton.onClick(click -> activateWaitingVersion());
    register(this::offer);
    Window.setInterval(ServiceWorkerUpdate::checkForUpdate, CHECK_MILLIS);
    HTMLDocument.current()
        .addEventListener(
            "visibilitychange",
            event -> {
              if (isVisible()) {
                checkForUpdate();
              }
            });
  }

  private void offer() {
    if (offered) {
      return;
    }
    offered = true;
    reloadButton.setHidden(false);
    announcement.setTextContent(ANNOUNCEMENT);
  }

  @JSFunctor
  private interface UpdateCallback extends JSObject {
    void run();
  }

  @JSBody(script = "return 'serviceWorker' in navigator;")
  private static native boolean isSupported();

  @JSBody(script = "return document.visibilityState === 'visible';")
  private static native boolean isVisible();

  @JSBody(
      params = {"onWaiting"},
      script =
          """
          navigator.serviceWorker.register('sw.js', { updateViaCache: 'none' })
            .then(function (registration) {
              function offerIfWaiting() {
                if (registration.waiting && navigator.serviceWorker.controller) { onWaiting(); }
              }
              offerIfWaiting();
              registration.addEventListener('updatefound', function () {
                var installing = registration.installing;
                if (!installing) { return; }
                installing.addEventListener('statechange', function () {
                  if (installing.state === 'installed') { offerIfWaiting(); }
                });
              });
            })
            .catch(function () {});
          """)
  private static native void register(UpdateCallback onWaiting);

  @JSBody(
      script =
          """
          navigator.serviceWorker.getRegistration()
            .then(function (registration) { if (registration) { return registration.update(); } })
            .catch(function () {});
          """)
  private static native void checkForUpdate();

  @JSBody(
      script =
          """
          navigator.serviceWorker.getRegistration().then(function (registration) {
            if (!registration || !registration.waiting) { location.reload(); return; }
            var reloading = false;
            navigator.serviceWorker.addEventListener('controllerchange', function () {
              if (reloading) { return; }
              reloading = true;
              location.reload();
            });
            registration.waiting.postMessage({ type: 'SKIP_WAITING' });
          });
          """)
  private static native void activateWaitingVersion();
}
