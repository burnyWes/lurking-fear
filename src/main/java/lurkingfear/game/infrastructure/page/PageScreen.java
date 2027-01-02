package lurkingfear.game.infrastructure.page;

import java.util.List;
import java.util.Optional;
import lurkingfear.game.domain.BriefingScreen;
import lurkingfear.game.domain.Button;
import lurkingfear.game.domain.MapPicture;
import lurkingfear.game.domain.MapScreen;
import lurkingfear.game.domain.MenuScreen;
import lurkingfear.game.domain.NoticeScreen;
import lurkingfear.game.domain.PlayerStatus;
import lurkingfear.game.domain.RecordRow;
import lurkingfear.game.domain.RecordScreen;
import lurkingfear.game.domain.RoundScreen;
import lurkingfear.game.domain.SafeView;
import lurkingfear.game.domain.Screen;
import lurkingfear.game.domain.ScreenArea;
import lurkingfear.game.domain.SplashScreen;
import lurkingfear.game.domain.TitleScreen;
import lurkingfear.game.domain.Turn;
import lurkingfear.game.domain.WeaponKind;
import lurkingfear.game.domain.WeaponStatus;
import org.teavm.jso.JSBody;
import org.teavm.jso.dom.html.HTMLCanvasElement;
import org.teavm.jso.dom.html.HTMLDocument;
import org.teavm.jso.dom.html.HTMLElement;

public final class PageScreen {

  static final String HEADING_ID = "heading";
  static final String CONTENT_ID = "content";
  static final String SURFACE_ID = "surface";
  static final String MAP_FRAME_ID = "map-frame";
  static final String MAP_ID = "map";
  static final String RECORD_FRAME_ID = "record-frame";
  static final String AMMO_ID = "ammo";
  static final String WEAPON_ID = "weapon";
  static final String ROUNDS_ID = "rounds";
  static final String RESERVE_ID = "reserve";
  static final String UNLIMITED_RESERVE = " / ∞";
  static final String RESERVE_SEPARATOR = " / ";
  static final String LIVES_ID = "lives";
  static final String LIVES_LEFT_ID = "lives-left";
  static final String INVULNERABLE_LIVES = "∞";
  static final String MEDIKITS_ID = "medikits";
  static final String MEDIKITS_LEFT_ID = "medikits-left";
  static final String HUD_SEPARATOR_CLASS = "hud-separator";
  static final String HUD_CLASS = "hud";
  static final String WEAPON_CLASS = "weapon";
  static final String CROSS_CLASS = "cross";
  static final String MEDIKIT_CLASS = "medikit";
  static final String EMPTY_CLASS = "empty";
  static final String RELOADING_CLASS = "reloading";
  static final String PISTOL_CLASS = "pistol";
  static final String SHOTGUN_CLASS = "shotgun";
  static final String SCREEN_ATTRIBUTE = "data-screen";
  static final String ROUND_SCREEN = "round";
  static final String BRIEFING_SCREEN = "briefing";
  static final String MAP_SCREEN = "map";
  static final String RECORD_SCREEN = "record";
  static final String MAP_HEADING_CLASS = "heading map-heading";
  static final String BRIEFING_CLASS = "briefing";
  static final String BRIEFING_HEADING_CLASS = "heading briefing-heading";
  static final String BRIEFING_TEXT_CLASS = "briefing-text";
  static final String BRIEFING_SCROLL_CLASS = "briefing-scroll";
  static final String BRIEFING_PROMPT_CLASS = "briefing-prompt";
  static final String TITLE_CLASS = "title";
  static final String SPLASH_CLASS = "title splash";
  static final String HEADING_CLASS = "heading";
  static final String SLOT_CLASS = "slot";
  static final String BUTTON_CLASS = "button";
  static final String BUTTON_LABEL_CLASS = "button-label";
  static final String BUTTON_VALUE_CLASS = "button-value";
  static final String BUTTON_EDGE_CLASS = "button-edge";
  static final String LEFT_EDGE_CLASS = "left";
  static final String RIGHT_EDGE_CLASS = "right";
  static final String LEFT_ARROW = "<";
  static final String RIGHT_ARROW = ">";
  static final String RECORD_CLASS = "record";
  static final String RECORD_HIGHLIGHT_CLASS = "record-highlight";
  static final String NOTICE_CLASS = "notice";
  static final String SAFE_DIAL_CLASS = "safe-dial";
  static final String TITLE = "Lurking Fear";

  private static final int OFF_SCREEN_LEFT = -100;
  private static final int OFF_SCREEN_RIGHT = 100;
  private static final int SCROLL_DELAY_MILLIS = 2000;
  private static final int MILLIS_PER_LINE = 2500;

  private final HTMLDocument document;
  private final HTMLElement heading;
  private final HTMLElement content;
  private final HTMLElement surface;
  private final HTMLElement ammo;
  private final HTMLElement weapon;
  private final HTMLElement rounds;
  private final HTMLElement reserve;
  private final HTMLElement lives;
  private final HTMLElement livesLeft;
  private final HTMLElement medikits;
  private final HTMLElement medikitsLeft;
  private final HTMLElement mapFrame;
  private final HTMLElement recordFrame;
  private final MapCanvas map;
  private Optional<HTMLElement> shownSlot = Optional.empty();

  private PageScreen(HTMLDocument document) {
    this.document = document;
    this.heading = document.getElementById(HEADING_ID);
    this.content = document.getElementById(CONTENT_ID);
    this.surface = document.getElementById(SURFACE_ID);
    this.ammo = document.getElementById(AMMO_ID);
    this.weapon = document.getElementById(WEAPON_ID);
    this.rounds = document.getElementById(ROUNDS_ID);
    this.reserve = document.getElementById(RESERVE_ID);
    this.lives = document.getElementById(LIVES_ID);
    this.livesLeft = document.getElementById(LIVES_LEFT_ID);
    this.medikits = document.getElementById(MEDIKITS_ID);
    this.medikitsLeft = document.getElementById(MEDIKITS_LEFT_ID);
    this.mapFrame = document.getElementById(MAP_FRAME_ID);
    this.recordFrame = document.getElementById(RECORD_FRAME_ID);
    this.map = new MapCanvas((HTMLCanvasElement) document.getElementById(MAP_ID));
  }

  public static PageScreen current() {
    return new PageScreen(HTMLDocument.current());
  }

  public void show(Screen screen) {
    if (screen instanceof RoundScreen round) {
      showRound(round.status());
      return;
    }
    hideHud();
    content.clear();
    showHeadingOf(screen);
    shownSlot = slotOf(screen);
    shownSlot.ifPresent(content::appendChild);
    showMapOf(screen);
    showRecordOf(screen);
    if (screen instanceof BriefingScreen briefing) {
      surface.setAttribute(SCREEN_ATTRIBUTE, BRIEFING_SCREEN);
      shownSlot.ifPresent(shown -> scrollThroughOnce(shown, briefing));
    }
  }

  private void scrollThroughOnce(HTMLElement briefing, BriefingScreen screen) {
    HTMLElement viewport = (HTMLElement) briefing.querySelector("." + BRIEFING_TEXT_CLASS);
    HTMLElement text = (HTMLElement) briefing.querySelector("." + BRIEFING_SCROLL_CLASS);
    scrollSlowly(
        viewport, text, SCROLL_DELAY_MILLIS, MILLIS_PER_LINE, screen.readingPace().factor());
  }

  public Optional<ScreenArea> mapFrame() {
    if (mapFrame.isHidden()) {
      return Optional.empty();
    }
    HTMLElement canvas = (HTMLElement) mapFrame.querySelector("#" + MAP_ID);
    double width = widthOf(canvas);
    double height = heightOf(canvas);
    if (width <= 0 || height <= 0) {
      return Optional.empty();
    }
    return Optional.of(new ScreenArea(leftOf(canvas), topOf(canvas), width, height));
  }

  public void redraw(MapPicture picture) {
    map.show(picture);
  }

  private void showMapOf(Screen screen) {
    if (screen instanceof MapScreen shownMap) {
      surface.setAttribute(SCREEN_ATTRIBUTE, MAP_SCREEN);
      mapFrame.setHidden(false);
      map.show(shownMap.picture());
    } else {
      hideMap();
    }
  }

  private void showRecordOf(Screen screen) {
    recordFrame.clear();
    if (screen instanceof RecordScreen record && record.buttonSlot().isPresent()) {
      surface.setAttribute(SCREEN_ATTRIBUTE, RECORD_SCREEN);
      recordFrame.appendChild(recordTableOf(record.highlight(), record.rows()));
      recordFrame.setHidden(false);
    } else {
      recordFrame.setHidden(true);
    }
  }

  private void hideRecord() {
    recordFrame.clear();
    recordFrame.setHidden(true);
  }

  private void hideMap() {
    mapFrame.setHidden(true);
    map.hide();
  }

  private void showRound(PlayerStatus status) {
    if (!ROUND_SCREEN.equals(surface.getAttribute(SCREEN_ATTRIBUTE))) {
      hideMap();
      hideRecord();
      content.clear();
      shownSlot = Optional.empty();
      hideHeading();
      surface.setAttribute(SCREEN_ATTRIBUTE, ROUND_SCREEN);
      ammo.setHidden(false);
      lives.setHidden(false);
    }
    WeaponStatus shownWeapon = status.weapon();
    weapon.setClassName(
        classesOf(
            WEAPON_CLASS,
            weaponClassOf(shownWeapon.kind()),
            shownWeapon.isExhausted() ? EMPTY_CLASS : ""));
    rounds.setTextContent(String.valueOf(shownWeapon.roundsInMagazine()));
    reserve.setTextContent(
        shownWeapon.reserve().map(count -> RESERVE_SEPARATOR + count).orElse(UNLIMITED_RESERVE));
    reserve.setClassName(
        classesOf(
            HUD_SEPARATOR_CLASS, shownWeapon.reserve().equals(Optional.of(0)) ? EMPTY_CLASS : ""));
    rounds.setClassName(
        classesOf(
            shownWeapon.isEmpty() ? EMPTY_CLASS : "",
            shownWeapon.reloading() ? RELOADING_CLASS : ""));
    livesLeft.setTextContent(
        status.invulnerable() ? INVULNERABLE_LIVES : String.valueOf(status.health().bitesLeft()));
    livesLeft.setClassName(status.health().isDead() ? EMPTY_CLASS : "");
    showMedikits(status.medikits());
  }

  private void showMedikits(Optional<Integer> carried) {
    medikits.setHidden(carried.isEmpty());
    carried.ifPresent(count -> {
      medikitsLeft.setTextContent(String.valueOf(count));
      medikitsLeft.setClassName(count == 0 ? EMPTY_CLASS : "");
    });
  }

  private static String classesOf(String... classes) {
    return String.join(" ", List.of(classes).stream().filter(name -> !name.isEmpty()).toList());
  }

  private static String weaponClassOf(WeaponKind kind) {
    return switch (kind) {
      case PISTOL -> PISTOL_CLASS;
      case SHOTGUN -> SHOTGUN_CLASS;
    };
  }

  private void hideHud() {
    surface.removeAttribute(SCREEN_ATTRIBUTE);
    ammo.setHidden(true);
    lives.setHidden(true);
  }

  public void slide(Screen screen, Turn turn) {
    hideHud();
    shownSlot.ifPresent(leaving -> slideOut(leaving, exitOffsetFor(turn)));
    showHeadingOf(screen);
    shownSlot = slotOf(screen);
    shownSlot.ifPresent(entering -> {
      content.appendChild(entering);
      slideIn(entering, -exitOffsetFor(turn));
    });
    showMapOf(screen);
    showRecordOf(screen);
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
      case MapScreen shownMap -> showHeading(shownMap.heading(), MAP_HEADING_CLASS);
      case RecordScreen record -> showHeading(record.heading(), HEADING_CLASS);
      case NoticeScreen notice -> showHeading(notice.heading(), HEADING_CLASS);
      case BriefingScreen briefing -> showHeading(briefing.heading(), BRIEFING_HEADING_CLASS);
      case RoundScreen round -> hideHeading();
      case SafeView safe -> showHeading(safe.heading(), HEADING_CLASS);
    }
  }

  private Optional<HTMLElement> slotOf(Screen screen) {
    return switch (screen) {
      case SplashScreen splash -> Optional.empty();
      case TitleScreen title -> title.button().map(this::slotWith);
      case MenuScreen menu -> menu.button().map(this::slotWith);
      case MapScreen shownMap -> shownMap.button().map(this::slotWith);
      case RecordScreen record -> slotOf(record);
      case NoticeScreen notice ->
          Optional.of(
              slot()
                  .withChild(
                      "p",
                      paragraph ->
                          paragraph.withAttr("class", NOTICE_CLASS).withText(notice.notice())));
      case BriefingScreen briefing -> Optional.of(briefingOf(briefing));
      case RoundScreen round -> Optional.empty();
      case SafeView safe -> Optional.of(slot().withChild(dialOf(safe)));
    };
  }

  private HTMLElement dialOf(SafeView safe) {
    HTMLElement dial = document.createElement("div");
    dial.setClassName(SAFE_DIAL_CLASS);
    dial.setInnerHTML(SafeDial.drawn(safe.mark(), safe.locked()));
    return dial;
  }

  private Optional<HTMLElement> slotOf(RecordScreen record) {
    if (record.buttonSlot().isPresent()) {
      return record.buttonSlot().get().button().map(this::slotWith);
    }
    return Optional.of(slot().withChild(recordTableOf(record.highlight(), record.rows())));
  }

  private HTMLElement briefingOf(BriefingScreen briefing) {
    HTMLElement shown = document.createElement("div");
    shown.setClassName(BRIEFING_CLASS);
    return shown
        .withChild(
            "div",
            viewport ->
                viewport
                    .withAttr("class", BRIEFING_TEXT_CLASS)
                    .withChild(
                        "div",
                        text -> {
                          text.setClassName(BRIEFING_SCROLL_CLASS);
                          briefing
                              .paragraphs()
                              .forEach(paragraph ->
                                  text.withChild("p", line -> line.withText(paragraph)));
                        }))
        .withChild(
            "p",
            prompt -> prompt.withAttr("class", BRIEFING_PROMPT_CLASS).withText(briefing.prompt()));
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
              if (button.edges().moreToTheLeft()) {
                shown.withChild(edgeArrow(LEFT_EDGE_CLASS, LEFT_ARROW));
              }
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
              if (button.edges().moreToTheRight()) {
                shown.withChild(edgeArrow(RIGHT_EDGE_CLASS, RIGHT_ARROW));
              }
            });
  }

  private HTMLElement edgeArrow(String side, String arrow) {
    HTMLElement edge = document.createElement("span");
    edge.setClassName(BUTTON_EDGE_CLASS + " " + side);
    edge.setAttribute("aria-hidden", "true");
    edge.setTextContent(arrow);
    return edge;
  }

  private HTMLElement recordTableOf(Optional<RecordRow> highlight, List<RecordRow> rows) {
    HTMLElement table = document.createElement("table");
    table.setClassName(RECORD_CLASS);
    highlight.ifPresent(row ->
        table.withChild("tr", line -> rowOf(line.withAttr("class", RECORD_HIGHLIGHT_CLASS), row)));
    rows.forEach(row -> table.withChild("tr", line -> rowOf(line, row)));
    return table;
  }

  private static void rowOf(HTMLElement line, RecordRow row) {
    line.withChild("th", label -> label.withText(row.label()))
        .withChild("td", value -> value.withText(row.value()));
  }

  @JSBody(params = "element", script = "return element.getBoundingClientRect().left;")
  private static native double leftOf(HTMLElement element);

  @JSBody(params = "element", script = "return element.getBoundingClientRect().top;")
  private static native double topOf(HTMLElement element);

  @JSBody(params = "element", script = "return element.getBoundingClientRect().width;")
  private static native double widthOf(HTMLElement element);

  @JSBody(params = "element", script = "return element.getBoundingClientRect().height;")
  private static native double heightOf(HTMLElement element);

  @JSBody(
      params = {"viewport", "text", "delayMillis", "millisPerLine", "paceFactor"},
      script =
          """
          if (!text.animate) { return; }
          requestAnimationFrame(function () {
            var overflow = text.scrollHeight - viewport.clientHeight;
            if (overflow <= 0) { return; }
            var lineHeight = parseFloat(getComputedStyle(text).lineHeight);
            var pixelsPerMilli = lineHeight / millisPerLine * paceFactor;
            text.animate(
              [{ transform: 'translateY(0)' }, { transform: 'translateY(' + (-overflow) + 'px)' }],
              { delay: delayMillis, duration: overflow / pixelsPerMilli,
                easing: 'linear', fill: 'forwards' });
          });
          """)
  private static native void scrollSlowly(
      HTMLElement viewport,
      HTMLElement text,
      int delayMillis,
      int millisPerLine,
      double paceFactor);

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
