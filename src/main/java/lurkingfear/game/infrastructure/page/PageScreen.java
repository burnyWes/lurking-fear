package lurkingfear.game.infrastructure.page;

import java.util.List;
import lurkingfear.game.domain.Button;
import lurkingfear.game.domain.EmptyScreen;
import lurkingfear.game.domain.MenuScreen;
import lurkingfear.game.domain.NoticeScreen;
import lurkingfear.game.domain.RecordRow;
import lurkingfear.game.domain.RecordScreen;
import lurkingfear.game.domain.ResultScreen;
import lurkingfear.game.domain.Screen;
import lurkingfear.game.domain.TitleScreen;
import org.teavm.jso.dom.html.HTMLDocument;
import org.teavm.jso.dom.html.HTMLElement;

public final class PageScreen {

  static final String HEADING_ID = "heading";
  static final String CONTENT_ID = "content";
  static final String TITLE_CLASS = "title";
  static final String HEADING_CLASS = "heading";
  static final String BUTTON_CLASS = "button";
  static final String BUTTON_LABEL_CLASS = "button-label";
  static final String BUTTON_VALUE_CLASS = "button-value";
  static final String RECORD_CLASS = "record";
  static final String NOTICE_CLASS = "notice";
  static final String TITLE = "Lurking Fear";

  private final HTMLElement heading;
  private final HTMLElement content;

  private PageScreen(HTMLElement heading, HTMLElement content) {
    this.heading = heading;
    this.content = content;
  }

  public static PageScreen current() {
    HTMLDocument document = HTMLDocument.current();
    return new PageScreen(document.getElementById(HEADING_ID), document.getElementById(CONTENT_ID));
  }

  public void show(Screen screen) {
    content.clear();
    switch (screen) {
      case TitleScreen title -> {
        showHeading(TITLE, TITLE_CLASS);
        title.button().ifPresent(this::addButton);
      }
      case MenuScreen menu -> {
        showHeading(menu.heading(), HEADING_CLASS);
        menu.button().ifPresent(this::addButton);
      }
      case ResultScreen result -> showHeading(result.heading(), HEADING_CLASS);
      case RecordScreen record -> {
        showHeading(record.heading(), HEADING_CLASS);
        addRecord(record.rows());
      }
      case NoticeScreen notice -> {
        showHeading(notice.heading(), HEADING_CLASS);
        content.withChild(
            "p", paragraph -> paragraph.withAttr("class", NOTICE_CLASS).withText(notice.notice()));
      }
      case EmptyScreen empty -> hideHeading();
    }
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

  private void addButton(Button button) {
    content.withChild(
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

  private void addRecord(List<RecordRow> rows) {
    content.withChild(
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
}
