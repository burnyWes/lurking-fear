package lurkingfear.game.infrastructure.page;

import java.util.List;
import java.util.Optional;
import lurkingfear.game.domain.Button;
import lurkingfear.game.domain.EmptyScreen;
import lurkingfear.game.domain.MenuScreen;
import lurkingfear.game.domain.NoticeScreen;
import lurkingfear.game.domain.RecordRow;
import lurkingfear.game.domain.RecordScreen;
import lurkingfear.game.domain.ResultScreen;
import lurkingfear.game.domain.Screen;
import lurkingfear.game.domain.SplashScreen;
import lurkingfear.game.domain.TitleScreen;
import lurkingfear.game.domain.Turn;
import org.teavm.jso.JSBody;
import org.teavm.jso.dom.html.HTMLDocument;
import org.teavm.jso.dom.html.HTMLElement;

public final class PageScreen {

  static final String HEADING_ID = "heading";
  static final String CONTENT_ID = "content";
  static final String TITLE_CLASS = "title";
  static final String SPLASH_CLASS = "title splash";
  static final String HEADING_CLASS = "heading";
  static final String SLOT_CLASS = "slot";
  static final String BUTTON_CLASS = "button";
  static final String BUTTON_LABEL_CLASS = "button-label";
  static final String BUTTON_VALUE_CLASS = "button-value";
  static final String RECORD_CLASS = "record";
  static final String NOTICE_CLASS = "notice";
  static final String TITLE = "Lurking Fear";

  private static final int OFF_SCREEN_LEFT = -100;
  private static final int OFF_SCREEN_RIGHT = 100;

  private final HTMLDocument document;
  private final HTMLElement heading;
  private final HTMLElement content;
  private Optional<HTMLElement> shownSlot = Optional.empty();

  private PageScreen(HTMLDocument document, HTMLElement heading, HTMLElement content) {
    this.document = document;
    this.heading = heading;
    this.content = content;
  }

  public static PageScreen current() {
    HTMLDocument document = HTMLDocument.current();
    return new PageScreen(
        document, document.getElementById(HEADING_ID), document.getElementById(CONTENT_ID));
  }

  public void show(Screen screen) {
    content.clear();
    showHeadingOf(screen);
    shownSlot = slotOf(screen);
    shownSlot.ifPresent(content::appendChild);
  }

  public void slide(Screen screen, Turn turn) {
    shownSlot.ifPresent(leaving -> slideOut(leaving, exitOffsetFor(turn)));
    showHeadingOf(screen);
    shownSlot = slotOf(screen);
    shownSlot.ifPresent(entering -> {
      content.appendChild(entering);
      slideIn(entering, -exitOffsetFor(turn));
    });
  }

  private static int exitOffsetFor(Turn turn) {
    return switch (turn) {
      case RIGHT -> OFF_SCREEN_LEFT;
      case LEFT -> OFF_SCREEN_RIGHT;
    };
  }

  private void showHeadingOf(Screen screen) {
    switch (screen) {
      case SplashScreen splash -> showHeading(TITLE, SPLASH_CLASS);
      case TitleScreen title -> showHeading(TITLE, TITLE_CLASS);
      case MenuScreen menu -> showHeading(menu.heading(), HEADING_CLASS);
      case ResultScreen result -> showHeading(result.heading(), HEADING_CLASS);
      case RecordScreen record -> showHeading(record.heading(), HEADING_CLASS);
      case NoticeScreen notice -> showHeading(notice.heading(), HEADING_CLASS);
      case EmptyScreen empty -> hideHeading();
    }
  }

  private Optional<HTMLElement> slotOf(Screen screen) {
    return switch (screen) {
      case SplashScreen splash -> Optional.empty();
      case TitleScreen title -> title.button().map(this::slotWith);
      case MenuScreen menu -> menu.button().map(this::slotWith);
      case RecordScreen record -> Optional.of(slotWith(record.rows()));
      case NoticeScreen notice ->
          Optional.of(
              slot()
                  .withChild(
                      "p",
                      paragraph ->
                          paragraph.withAttr("class", NOTICE_CLASS).withText(notice.notice())));
      case ResultScreen result -> Optional.empty();
      case EmptyScreen empty -> Optional.empty();
    };
  }

  private void showHeading(String text, String styleClass) {
    heading.setClassName(styleClass);
    heading.setTextContent(text);
    heading.setHidden(false);
  }

  private void hideHeading() {
    heading.setTextContent("");
    heading.setHidden(true);
  }

  private HTMLElement slot() {
    HTMLElement slot = document.createElement("div");
    slot.setClassName(SLOT_CLASS);
    return slot;
  }

  private HTMLElement slotWith(Button button) {
    return slot()
        .withChild(
            "div",
            shown -> {
              shown.setClassName(BUTTON_CLASS);
              shown.withChild(
                  "span",
                  label -> label.withAttr("class", BUTTON_LABEL_CLASS).withText(button.label()));
              button
                  .value()
                  .ifPresent(value ->
                      shown.withChild(
                          "span",
                          valueText ->
                              valueText.withAttr("class", BUTTON_VALUE_CLASS).withText(value)));
            });
  }

  private HTMLElement slotWith(List<RecordRow> rows) {
    return slot()
        .withChild(
            "table",
            table -> {
              table.setClassName(RECORD_CLASS);
              rows.forEach(row ->
                  table.withChild(
                      "tr",
                      line ->
                          line.withChild("th", label -> label.withText(row.label()))
                              .withChild("td", value -> value.withText(row.value()))));
            });
  }

  @JSBody(
      params = {"element", "fromViewportWidths"},
      script =
          """
          if (!element.animate
              || window.matchMedia('(prefers-reduced-motion: reduce)').matches) { return; }
          element.animate(
            [{ transform: 'translateX(' + fromViewportWidths + 'vw)' }, { transform: 'none' }],
            { duration: 350, easing: 'ease-out' });
          """)
  private static native void slideIn(HTMLElement element, int fromViewportWidths);

  @JSBody(
      params = {"element", "toViewportWidths"},
      script =
          """
          if (!element.animate
              || window.matchMedia('(prefers-reduced-motion: reduce)').matches) {
            element.remove();
            return;
          }
          var current = getComputedStyle(element).transform;
          if (element.getAnimations) {
            element.getAnimations().forEach(function (running) { running.cancel(); });
          }
          var leaving = element.animate(
            [{ transform: current }, { transform: 'translateX(' + toViewportWidths + 'vw)' }],
            { duration: 350, easing: 'ease-out', fill: 'forwards' });
          leaving.onfinish = function () { element.remove(); };
          """)
  private static native void slideOut(HTMLElement element, int toViewportWidths);
}
