package lurkingfear.game.infrastructure.page;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.regex.MatchResult;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;

class PagePaletteTest {

  private static final Path PAGE = Path.of("src/main/webapp/index.html");
  private static final Pattern STYLE = Pattern.compile("<style>(.*?)</style>", Pattern.DOTALL);
  private static final Pattern PALETTE = Pattern.compile(":root[^{]*\\{[^}]*}");
  private static final Pattern NORMAL_PALETTE = Pattern.compile(":root\\s*\\{([^}]*)}");
  private static final Pattern INVERTED_PALETTE =
      Pattern.compile(":root\\[" + PageColors.ATTRIBUTE + "\\s*=\\s*'inverted'\\]\\s*\\{([^}]*)}");
  private static final Pattern VARIABLE =
      Pattern.compile("(--[\\w-]+)\\s*:\\s*#([0-9a-fA-F]{6})\\s*;");
  private static final Pattern COLOR =
      Pattern.compile(
          "#[0-9a-fA-F]{3,8}\\b"
              + "|\\b(?:rgba?|hsla?|oklch|oklab|lab|lch|color-mix)\\("
              + "|(?<![-\\w])(?:white|black|red|green|blue|yellow|gray|grey)(?![-\\w])",
          Pattern.CASE_INSENSITIVE);

  @Test
  void the_palette_consists_of_surface_ink_accent_button_frame_map_colors_shade_glow_and_heal()
      throws IOException {
    Map<String, String> normal = variablesIn(NORMAL_PALETTE, styleOf(page()));

    assertThat(normal)
        .isEqualTo(
            Map.ofEntries(
                Map.entry("--surface", "000000"),
                Map.entry("--ink", "ffffff"),
                Map.entry("--accent", "a0102a"),
                Map.entry("--button-frame", "ff2040"),
                Map.entry("--map-floor", "102aa0"),
                Map.entry("--map-obstacle", "040b2c"),
                Map.entry("--map-find", "6e0c1c"),
                Map.entry("--map-wall", "ffffff"),
                Map.entry("--map-player", "80ff80"),
                Map.entry("--map-exit-blink", "ffffff"),
                Map.entry("--wall-shade", "050d30"),
                Map.entry("--window-glow", "2e3a52"),
                Map.entry("--heal", "10a02a")));
  }

  @Test
  void defines_every_color_of_the_page_in_the_palette() throws IOException {
    String outsideThePalette = PALETTE.matcher(styleOf(page())).replaceAll("");

    assertThat(COLOR.matcher(outsideThePalette).results().map(MatchResult::group)).isEmpty();
  }

  @Test
  void inverts_every_color_of_the_palette_exactly() throws IOException {
    String style = styleOf(page());
    Map<String, String> normal = variablesIn(NORMAL_PALETTE, style);
    Map<String, String> inverted = variablesIn(INVERTED_PALETTE, style);

    assertThat(normal).isNotEmpty();
    assertThat(inverted.keySet()).isEqualTo(normal.keySet());
    normal.forEach((name, color) ->
        assertThat(inverted.get(name)).as(name).isEqualToIgnoringCase(complementOf(color)));
  }

  @Test
  void the_inline_script_uses_the_key_and_attribute_of_the_adapter() throws IOException {
    String page = page();

    assertThat(page).contains("'" + PageColors.STORAGE_KEY + "'");
    assertThat(page).contains("'" + PageColors.ATTRIBUTE + "'");
    assertThat(INVERTED_PALETTE.matcher(styleOf(page)).find()).isTrue();
  }

  private static Map<String, String> variablesIn(Pattern palette, String style) {
    Matcher block = palette.matcher(style);
    assertThat(block.find()).as(palette.pattern()).isTrue();
    Map<String, String> variables = new LinkedHashMap<>();
    Matcher variable = VARIABLE.matcher(block.group(1));
    while (variable.find()) {
      variables.put(variable.group(1), variable.group(2));
    }
    return variables;
  }

  private static String complementOf(String hex) {
    StringBuilder complement = new StringBuilder();
    for (int channel = 0; channel < hex.length(); channel += 2) {
      int value = Integer.parseInt(hex.substring(channel, channel + 2), 16);
      complement.append(String.format("%02x", 255 - value));
    }
    return complement.toString();
  }

  private static String styleOf(String page) {
    Matcher style = STYLE.matcher(page);
    assertThat(style.find()).as("style block").isTrue();
    return style.group(1);
  }

  private static String page() throws IOException {
    return Files.readString(PAGE);
  }
}
