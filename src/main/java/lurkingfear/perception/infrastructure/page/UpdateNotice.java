package lurkingfear.perception.infrastructure.page;

import org.teavm.jso.JSBody;
import org.teavm.jso.JSFunctor;
import org.teavm.jso.JSObject;
import org.teavm.jso.browser.Window;
import org.teavm.jso.dom.html.HTMLDocument;
import org.teavm.jso.dom.html.HTMLElement;

public final class UpdateNotice {

  private static final int CHECK_MILLIS = 30_000;

  private final HTMLElement reloadButton;
  private final String loadedVersion;
  private String publishedVersion;

  private UpdateNotice(HTMLElement reloadButton, String loadedVersion) {
    this.reloadButton = reloadButton;
    this.loadedVersion = loadedVersion;
  }

  public static UpdateNotice current() {
    HTMLDocument document = HTMLDocument.current();
    return new UpdateNotice(
        document.getElementById("update"),
        document.getDocumentElement().getAttribute("data-version"));
  }

  public void watch() {
    reloadButton.onClick(click -> loadVersion(publishedVersion));
    checkForNewVersion();
    Window.setInterval(this::checkForNewVersion, CHECK_MILLIS);
    HTMLDocument.current().addEventListener("visibilitychange", event -> checkForNewVersion());
  }

  private void checkForNewVersion() {
    fetchPublishedVersion(this::offerIfNewer);
  }

  private void offerIfNewer(String version) {
    if (!version.isBlank() && !version.equals(loadedVersion)) {
      publishedVersion = version;
      reloadButton.setHidden(false);
    }
  }

  @JSFunctor
  private interface VersionCallback extends JSObject {
    void accept(String version);
  }

  @JSBody(
      params = {"onVersion"},
      script =
          """
          fetch('version.txt?checked=' + Date.now(), { cache: 'no-store' })
            .then(function (response) { return response.ok ? response.text() : ''; })
            .then(function (text) { onVersion(text.trim()); })
            .catch(function () {});
          """)
  private static native void fetchPublishedVersion(VersionCallback onVersion);

  @JSBody(
      params = {"version"},
      script = "location.replace(location.pathname + '?v=' + encodeURIComponent(version));")
  private static native void loadVersion(String version);
}
