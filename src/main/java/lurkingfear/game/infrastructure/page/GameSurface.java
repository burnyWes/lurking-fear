package lurkingfear.game.infrastructure.page;

import lurkingfear.game.domain.Announcement;
import org.teavm.jso.dom.events.EventTarget;
import org.teavm.jso.dom.html.HTMLDocument;
import org.teavm.jso.dom.html.HTMLElement;

public final class GameSurface {

  private final HTMLElement intro;
  private final HTMLElement surface;
  private final HTMLElement lastAnnouncement;

  private GameSurface(HTMLElement intro, HTMLElement surface, HTMLElement lastAnnouncement) {
    this.intro = intro;
    this.surface = surface;
    this.lastAnnouncement = lastAnnouncement;
  }

  public static GameSurface current() {
    HTMLDocument document = HTMLDocument.current();
    return new GameSurface(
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

  public void clearAnnouncement() {
    lastAnnouncement.setInnerText("");
  }

  public EventTarget touchArea() {
    return surface;
  }
}
