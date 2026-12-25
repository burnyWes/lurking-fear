package lurkingfear.game.infrastructure.page;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;

class PageLayoutTest {

  private static final Path PAGE = Path.of("src/main/webapp/index.html");

  @Test
  void the_surface_holds_heading_content_and_announcement() throws IOException {
    String page = Files.readString(PAGE);

    assertThat(page)
        .contains(
            "id=\"" + PageScreen.HEADING_ID + "\"",
            "id=\"" + PageScreen.CONTENT_ID + "\"",
            "id=\"announcement\"");
  }

  @Test
  void the_style_defines_every_class_the_screen_uses() throws IOException {
    String page = Files.readString(PAGE);

    for (String styleClass :
        new String[] {
          PageScreen.TITLE_CLASS,
          PageScreen.HEADING_CLASS,
          PageScreen.SLOT_CLASS,
          PageScreen.BUTTON_CLASS,
          PageScreen.BUTTON_LABEL_CLASS,
          PageScreen.BUTTON_VALUE_CLASS,
          PageScreen.RECORD_CLASS,
          PageScreen.NOTICE_CLASS
        }) {
      assertThat(Pattern.compile("\\." + styleClass + "\\b[^{]*\\{").matcher(page).find())
          .as(styleClass)
          .isTrue();
    }
  }

  @Test
  void the_title_backdrop_points_to_an_existing_image() throws IOException {
    Matcher backdrop =
        Pattern.compile("\\." + PageScreen.TITLE_CLASS + "::before\\s*\\{[^}]*url\\('([^']+)'\\)")
            .matcher(Files.readString(PAGE));

    assertThat(backdrop.find()).isTrue();
    assertThat(PAGE.resolveSibling(backdrop.group(1))).isRegularFile();
  }

  @Test
  void the_start_page_shows_the_same_title() throws IOException {
    assertThat(Files.readString(PAGE))
        .contains("<h1 class=\"" + PageScreen.TITLE_CLASS + "\">" + PageScreen.TITLE + "</h1>");
  }
}
