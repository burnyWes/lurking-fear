package lurkingfear.game.infrastructure.page;

import static org.assertj.core.api.Assertions.assertThat;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.Test;

class PageLayoutTest {

  private static final Path PAGE = Path.of("src/main/webapp/index.html");
  private static final byte[] PNG_SIGNATURE = {(byte) 0x89, 'P', 'N', 'G', '\r', '\n', 0x1a, '\n'};
  private static final int COLOR_TYPE_OFFSET = 25;
  private static final byte RGBA_COLOR_TYPE = 6;
  private static final int TRANSPARENT = 0;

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
  void every_touch_lands_on_the_surface_itself_so_replaced_screens_cannot_swallow_it()
      throws IOException {
    String page = Files.readString(PAGE);

    assertThat(page).contains("#surface * { pointer-events: none; }");
  }

  @Test
  void the_surface_holds_the_hud() throws IOException {
    String page = Files.readString(PAGE);

    assertThat(page)
        .contains(
            "id=\"" + PageScreen.SURFACE_ID + "\"",
            "id=\"" + PageScreen.AMMO_ID + "\"",
            "id=\"" + PageScreen.WEAPON_ID + "\"",
            "id=\"" + PageScreen.ROUNDS_ID + "\"",
            "id=\"" + PageScreen.RESERVE_ID + "\"",
            "id=\"" + PageScreen.LIVES_ID + "\"",
            "id=\"" + PageScreen.LIVES_LEFT_ID + "\"",
            "id=\"" + PageScreen.MEDIKITS_ID + "\" hidden",
            "id=\"" + PageScreen.MEDIKITS_LEFT_ID + "\"");
  }

  @Test
  void the_medikits_stand_beside_the_lives() throws IOException {
    String page = Files.readString(PAGE);

    assertThat(page.indexOf("id=\"" + PageScreen.MEDIKITS_ID + "\""))
        .isGreaterThan(page.indexOf("id=\"" + PageScreen.LIVES_LEFT_ID + "\""));
  }

  @Test
  void an_empty_reserve_is_drawn_in_the_accent_color() throws IOException {
    assertThat(Files.readString(PAGE))
        .contains("class=\"" + PageScreen.HUD_SEPARATOR_CLASS + "\"")
        .contains(".hud ." + PageScreen.EMPTY_CLASS + " { color: var(--accent); }");
  }

  @Test
  void an_exhausted_weapon_is_drawn_in_the_accent_color() throws IOException {
    assertThat(Files.readString(PAGE))
        .contains(".weapon." + PageScreen.EMPTY_CLASS + " { background: var(--accent); }");
  }

  @Test
  void the_surface_holds_the_map_frame_with_its_canvas() throws IOException {
    String page = Files.readString(PAGE);

    assertThat(page)
        .contains(
            "<div id=\""
                + PageScreen.MAP_FRAME_ID
                + "\" hidden><canvas id=\""
                + PageScreen.MAP_ID
                + "\"></canvas></div>");
  }

  @Test
  void the_surface_holds_the_record_frame_hidden_above_the_content() throws IOException {
    String page = Files.readString(PAGE);
    String frame = "<div id=\"" + PageScreen.RECORD_FRAME_ID + "\" hidden></div>";

    assertThat(page).contains(frame);
    assertThat(page.indexOf(frame))
        .isLessThan(page.indexOf("id=\"" + PageScreen.CONTENT_ID + "\""));
    assertThat(page)
        .containsPattern(
            "#" + PageScreen.RECORD_FRAME_ID + "\\[hidden\\][^{]*\\{[^}]*display:\\s*none");
  }

  @Test
  void the_record_screen_with_a_button_has_its_own_layout() throws IOException {
    assertThat(Files.readString(PAGE))
        .containsPattern(
            "#surface\\[data-screen='"
                + PageScreen.RECORD_SCREEN
                + "'\\]\\s*\\{[^}]*grid-template-rows");
  }

  @Test
  void the_record_screen_with_a_button_hides_the_announcement_line() throws IOException {
    assertThat(Files.readString(PAGE))
        .containsPattern(
            "#surface\\[data-screen='"
                + PageScreen.RECORD_SCREEN
                + "'\\] #announcement\\s*\\{[^}]*display:\\s*none");
  }

  @Test
  void the_map_screen_has_its_own_layout() throws IOException {
    assertThat(Files.readString(PAGE))
        .containsPattern(
            "#surface\\[data-screen='"
                + PageScreen.MAP_SCREEN
                + "'\\]\\s*\\{[^}]*grid-template-rows");
  }

  @Test
  void the_surface_holds_the_effects() throws IOException {
    String page = Files.readString(PAGE);

    assertThat(page)
        .contains(
            "id=\"" + PageEffects.SHADES_ID + "\"",
            "id=\"" + PageEffects.WINDOWS_ID + "\"",
            "id=\"" + PageEffects.TUBES_ID + "\"",
            "id=\"" + PageEffects.MUZZLE_ID + "\"",
            "id=\"" + PageEffects.PULSE_ID + "\"",
            "id=\"" + PageEffects.VIGNETTE_ID + "\"",
            "id=\""
                + PageEffects.HEAL_VIGNETTE_ID
                + "\" class=\""
                + PageEffects.EFFECT_CLASS
                + "\"");
  }

  @Test
  void the_heal_vignette_fades_into_the_heal_color() throws IOException {
    assertThat(Files.readString(PAGE))
        .contains(
            "#"
                + PageEffects.HEAL_VIGNETTE_ID
                + " { background: radial-gradient(ellipse at center, transparent 45%,"
                + " var(--heal) 100%); }");
  }

  @Test
  void the_muzzle_flash_lies_beneath_pulse_and_vignette() throws IOException {
    String page = Files.readString(PAGE);

    assertThat(page.indexOf("id=\"" + PageEffects.MUZZLE_ID + "\""))
        .isLessThan(page.indexOf("id=\"" + PageEffects.PULSE_ID + "\""))
        .isLessThan(page.indexOf("id=\"" + PageEffects.VIGNETTE_ID + "\""));
  }

  @Test
  void the_wall_shades_lie_beneath_all_other_effects() throws IOException {
    String page = Files.readString(PAGE);

    assertThat(page.indexOf("id=\"" + PageEffects.SHADES_ID + "\""))
        .isPositive()
        .isLessThan(page.indexOf("id=\"" + PageEffects.MUZZLE_ID + "\""));
  }

  @Test
  void the_wall_shades_stay_visible_while_the_other_effects_wait() throws IOException {
    assertThat(Files.readString(PAGE))
        .containsPattern("#surface > #" + PageEffects.SHADES_ID + "\\s*\\{[^}]*opacity:\\s*1");
  }

  @Test
  void the_window_light_lies_between_wall_shades_and_tube_flickers() throws IOException {
    String page = Files.readString(PAGE);

    assertThat(page.indexOf("id=\"" + PageEffects.WINDOWS_ID + "\""))
        .isGreaterThan(page.indexOf("id=\"" + PageEffects.SHADES_ID + "\""))
        .isLessThan(page.indexOf("id=\"" + PageEffects.TUBES_ID + "\""));
  }

  @Test
  void the_window_light_stays_visible_while_the_other_effects_wait() throws IOException {
    assertThat(Files.readString(PAGE))
        .containsPattern("#surface > #" + PageEffects.WINDOWS_ID + "\\s*\\{[^}]*opacity:\\s*1");
  }

  @Test
  void the_window_and_its_floor_glow_in_the_window_color() throws IOException {
    String page = Files.readString(PAGE);

    for (String windowClass :
        new String[] {PageEffects.WINDOW_CLASS, PageEffects.WINDOW_FLOOR_CLASS}) {
      assertThat(page)
          .as(windowClass)
          .containsPattern(
              "\\." + windowClass + "\\s*\\{[^}]*var\\(--window-glow\\)[^}]*transparent");
    }
  }

  @Test
  void the_tube_flickers_lie_between_wall_shades_and_muzzle_flash() throws IOException {
    String page = Files.readString(PAGE);

    assertThat(page.indexOf("id=\"" + PageEffects.TUBES_ID + "\""))
        .isGreaterThan(page.indexOf("id=\"" + PageEffects.SHADES_ID + "\""))
        .isLessThan(page.indexOf("id=\"" + PageEffects.MUZZLE_ID + "\""));
  }

  @Test
  void the_tube_flickers_stay_visible_while_the_other_effects_wait() throws IOException {
    assertThat(Files.readString(PAGE))
        .containsPattern("#surface > #" + PageEffects.TUBES_ID + "\\s*\\{[^}]*opacity:\\s*1");
  }

  @Test
  void the_tube_flicker_is_a_soft_patch_of_ink() throws IOException {
    assertThat(Files.readString(PAGE))
        .containsPattern(
            "\\." + PageEffects.TUBE_CLASS + "\\s*\\{[^}]*var\\(--ink\\)[^}]*transparent");
  }

  @Test
  void the_wall_shade_core_follows_the_nearness() throws IOException {
    assertThat(Files.readString(PAGE))
        .containsPattern(
            "\\."
                + PageEffects.SHADE_CLASS
                + "\\s*\\{[^}]*var\\(--core-start[^}]*var\\(--core-end");
  }

  @Test
  void the_wall_shade_is_painted_in_its_own_color() throws IOException {
    assertThat(Files.readString(PAGE))
        .containsPattern("\\." + PageEffects.SHADE_CLASS + "\\s*\\{[^}]*var\\(--wall-shade\\)");
  }

  @Test
  void the_muzzle_flash_is_styled_for_both_weapons() throws IOException {
    String page = Files.readString(PAGE);

    for (String weaponClass : new String[] {PageEffects.PISTOL_CLASS, PageEffects.SHOTGUN_CLASS}) {
      assertThat(page)
          .as(weaponClass)
          .containsPattern(
              "#"
                  + PageEffects.MUZZLE_ID
                  + "\\."
                  + weaponClass
                  + "\\s*\\{[^}]*var\\(--ink\\)[^}]*var\\(--surface\\)");
    }
  }

  @Test
  void the_weapon_masks_point_to_png_images_with_transparency() throws IOException {
    Matcher mask =
        Pattern.compile("(?<!-webkit-)mask-image:\\s*url\\('([^']+)'\\)")
            .matcher(Files.readString(PAGE));
    int masks = 0;

    while (mask.find()) {
      masks++;
      byte[] image = Files.readAllBytes(PAGE.resolveSibling(mask.group(1)));
      assertThat(Arrays.copyOfRange(image, 0, PNG_SIGNATURE.length))
          .as(mask.group(1))
          .isEqualTo(PNG_SIGNATURE);
      assertThat(image[COLOR_TYPE_OFFSET]).as(mask.group(1)).isEqualTo(RGBA_COLOR_TYPE);
      assertThat(cornerAlphasOf(PAGE.resolveSibling(mask.group(1))))
          .as(mask.group(1) + " is cut out")
          .containsOnly(TRANSPARENT);
    }

    assertThat(masks).isEqualTo(2);
  }

  private static List<Integer> cornerAlphasOf(Path file) throws IOException {
    BufferedImage image = ImageIO.read(file.toFile());
    int right = image.getWidth() - 1;
    int bottom = image.getHeight() - 1;
    return List.of(
        alphaAt(image, 0, 0),
        alphaAt(image, right, 0),
        alphaAt(image, 0, bottom),
        alphaAt(image, right, bottom));
  }

  private static int alphaAt(BufferedImage image, int x, int y) {
    return image.getRGB(x, y) >>> 24;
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
          PageScreen.BUTTON_EDGE_CLASS,
          PageScreen.RECORD_CLASS,
          PageScreen.RECORD_HIGHLIGHT_CLASS,
          PageScreen.NOTICE_CLASS,
          PageScreen.BRIEFING_CLASS,
          PageScreen.BRIEFING_TEXT_CLASS,
          PageScreen.BRIEFING_SCROLL_CLASS,
          PageScreen.BRIEFING_PROMPT_CLASS,
          PageScreen.HUD_CLASS,
          PageScreen.WEAPON_CLASS,
          PageScreen.CROSS_CLASS,
          PageScreen.MEDIKIT_CLASS,
          PageScreen.EMPTY_CLASS,
          PageScreen.RELOADING_CLASS,
          PageScreen.PISTOL_CLASS,
          PageScreen.SHOTGUN_CLASS,
          PageEffects.EFFECT_CLASS
        }) {
      assertThat(Pattern.compile("\\." + styleClass + "\\b[^{]*\\{").matcher(page).find())
          .as(styleClass)
          .isTrue();
    }
  }

  @Test
  void the_edge_arrows_sit_on_both_sides_and_blink() throws IOException {
    String page = Files.readString(PAGE);
    String edge = "\\." + PageScreen.BUTTON_EDGE_CLASS;

    assertThat(page)
        .containsPattern(edge + "\\." + PageScreen.LEFT_EDGE_CLASS + "\\s*\\{[^}]*left:")
        .containsPattern(edge + "\\." + PageScreen.RIGHT_EDGE_CLASS + "\\s*\\{[^}]*right:")
        .containsPattern(
            edge
                + "\\s*\\{[^}]*var\\(--button-frame\\)[^}]*animation:\\s*edge-blink 1s steps\\(1\\)")
        .containsPattern("@keyframes edge-blink\\s*\\{\\s*50%\\s*\\{\\s*color:\\s*var\\(--ink\\)");
  }

  @Test
  void the_edge_arrows_stand_still_for_reduced_motion() throws IOException {
    assertThat(reducedMotionRulesOf(Files.readString(PAGE)))
        .containsPattern("\\." + PageScreen.BUTTON_EDGE_CLASS + "\\s*\\{[^}]*animation:\\s*none");
  }

  @Test
  void the_scary_button_is_a_breathing_light_without_frame() throws IOException {
    String page = Files.readString(PAGE);

    assertThat(page)
        .containsPattern("button, \\.button\\s*\\{[^}]*border:\\s*none[^}]*background:\\s*none")
        .containsPattern(
            "\\.slot \\.button::before, #intro button::before\\s*\\{[^}]*"
                + "radial-gradient\\(ellipse closest-side, var\\(--accent\\)[^}]*"
                + "animation:\\s*breathe 5s ease-in-out infinite")
        .containsPattern("@keyframes breathe\\s*\\{");
  }

  @Test
  void the_cute_button_is_a_glowing_neon_sign() throws IOException {
    String cute = ":root\\[" + PageMood.ATTRIBUTE + "='" + PageMood.CUTE + "'\\]";

    assertThat(Files.readString(PAGE))
        .containsPattern(
            cute
                + " \\.slot \\.button\\s*\\{[^}]*border:\\s*3px solid var\\(--button-frame\\)"
                + "[^}]*box-shadow:[^}]*text-shadow:[^}]*animation:\\s*neon-pulse")
        .containsPattern(cute + " \\.slot \\.button::before\\s*\\{\\s*content:\\s*none")
        .containsPattern("@keyframes neon-pulse\\s*\\{");
  }

  @Test
  void breathing_and_pulsing_stand_still_for_reduced_motion() throws IOException {
    assertThat(reducedMotionRulesOf(Files.readString(PAGE)))
        .containsPattern(
            "\\.slot \\.button::before, #intro button::before\\s*\\{\\s*animation:\\s*none")
        .containsPattern(
            ":root\\["
                + PageMood.ATTRIBUTE
                + "='"
                + PageMood.CUTE
                + "'\\] \\.slot \\.button\\s*"
                + "\\{\\s*animation:\\s*none");
  }

  private static String reducedMotionRulesOf(String page) {
    Matcher rules =
        Pattern.compile("@media \\(prefers-reduced-motion: reduce\\)\\s*\\{(.*?\\})\\s*\\}")
            .matcher(page);
    StringBuilder all = new StringBuilder();
    while (rules.find()) {
      all.append(rules.group(1));
    }
    return all.toString();
  }

  @Test
  void the_briefing_and_map_headings_are_styled_as_smaller_headings() throws IOException {
    String page = Files.readString(PAGE);

    for (String styleClass :
        (PageScreen.BRIEFING_HEADING_CLASS + " " + PageScreen.MAP_HEADING_CLASS).split(" ")) {
      assertThat(Pattern.compile("\\." + styleClass + "\\b[^{]*\\{").matcher(page).find())
          .as(styleClass)
          .isTrue();
    }
  }

  @Test
  void the_briefing_text_sets_a_numeric_line_height_to_scroll_by() throws IOException {
    Matcher text =
        Pattern.compile("\\." + PageScreen.BRIEFING_TEXT_CLASS + "\\s*\\{([^}]*)\\}")
            .matcher(Files.readString(PAGE));

    assertThat(text.find()).isTrue();
    assertThat(text.group(1)).containsPattern("line-height:\\s*[0-9.]+;");
  }

  @Test
  void the_briefing_hides_the_announcement_line() throws IOException {
    assertThat(Files.readString(PAGE))
        .containsPattern(
            "#surface\\[data-screen='"
                + PageScreen.BRIEFING_SCREEN
                + "'\\] #announcement\\s*\\{[^}]*display:\\s*none");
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
