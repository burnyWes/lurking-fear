package lurkingfear.perception.infrastructure.page;

import lurkingfear.perception.domain.Announcement;
import org.teavm.jso.dom.events.EventTarget;
import org.teavm.jso.dom.html.HTMLDocument;
import org.teavm.jso.dom.html.HTMLElement;

public final class MeasurementSurface {

  private final HTMLElement intro;
  private final HTMLElement surface;
  private final HTMLElement lastAnnouncement;

  private MeasurementSurface(HTMLElement intro, HTMLElement surface, HTMLElement lastAnnouncement) {
    this.intro = intro;
    this.surface = surface;
    this.lastAnnouncement = lastAnnouncement;
  }

  public static MeasurementSurface current() {
    HTMLDocument document = HTMLDocument.current();
    return new MeasurementSurface(
        document.getElementById("intro"),
        document.getElementById("surface"),
        document.getElementById("announcement"));
  }

  public void replaceIntro() {
    intro.setHidden(true);
    surface.setHidden(false);
  }

  public void show(Announcement announcement) {
    lastAnnouncement.setInnerText(announcement.text());
  }

  public EventTarget touchArea() {
    return surface;
  }
}
