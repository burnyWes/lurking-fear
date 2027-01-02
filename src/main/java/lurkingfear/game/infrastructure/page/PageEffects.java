package lurkingfear.game.infrastructure.page;

import java.util.ArrayList;
import java.util.List;
import lurkingfear.game.domain.Flash;
import lurkingfear.game.domain.TubeFlicker;
import lurkingfear.game.domain.WallShade;
import lurkingfear.game.domain.WindowGlow;
import org.teavm.jso.JSBody;
import org.teavm.jso.dom.html.HTMLDocument;
import org.teavm.jso.dom.html.HTMLElement;

public final class PageEffects {

  static final String SHADES_ID = "shades";
  static final String WINDOWS_ID = "windows";
  static final String TUBES_ID = "tubes";
  static final String MUZZLE_ID = "muzzle";
  static final String PULSE_ID = "pulse";
  static final String VIGNETTE_ID = "vignette";
  static final String HEAL_VIGNETTE_ID = "heal-vignette";
  static final String EFFECT_CLASS = "effect";
  static final String SHADE_CLASS = "shade";
  static final String WINDOW_CLASS = "window";
  static final String WINDOW_FLOOR_CLASS = "window-floor";
  static final String TUBE_CLASS = "tube";
  static final String PISTOL_CLASS = "pistol";
  static final String SHOTGUN_CLASS = "shotgun";

  private static final int PISTOL_FLASH_MILLIS = 150;
  private static final int SHOTGUN_FLASH_MILLIS = 300;

  private static final double PERCENT = 100;
  private static final double MIDDLE = 0.5;
  private static final double WINDOW_OPACITY = 0.3;
  private static final double FLOOR_WIDTH_PER_WINDOW_WIDTH = 2;

  private final HTMLElement shades;
  private final List<HTMLElement> shadePool = new ArrayList<>();
  private final HTMLElement windows;
  private final List<HTMLElement> windowPool = new ArrayList<>();
  private final List<HTMLElement> windowFloorPool = new ArrayList<>();
  private final HTMLElement tubes;
  private final HTMLElement muzzle;
  private final HTMLElement pulse;
  private final HTMLElement vignette;
  private final HTMLElement healVignette;

  private PageEffects(
      HTMLElement shades,
      HTMLElement windows,
      HTMLElement tubes,
      HTMLElement muzzle,
      HTMLElement pulse,
      HTMLElement vignette,
      HTMLElement healVignette) {
    this.shades = shades;
    this.windows = windows;
    this.tubes = tubes;
    this.muzzle = muzzle;
    this.pulse = pulse;
    this.vignette = vignette;
    this.healVignette = healVignette;
  }

  public static PageEffects current() {
    HTMLDocument document = HTMLDocument.current();
    return new PageEffects(
        document.getElementById(SHADES_ID),
        document.getElementById(WINDOWS_ID),
        document.getElementById(TUBES_ID),
        document.getElementById(MUZZLE_ID),
        document.getElementById(PULSE_ID),
        document.getElementById(VIGNETTE_ID),
        document.getElementById(HEAL_VIGNETTE_ID));
  }

  public void flash(Flash flash) {
    switch (flash) {
      case HEARTBEAT -> beat(pulse);
      case HIT -> fadeOut(vignette);
      case HEAL -> fadeOut(healVignette);
      case DEATH -> hold(vignette);
      case PISTOL_SHOT -> blaze(muzzle, EFFECT_CLASS + " " + PISTOL_CLASS, PISTOL_FLASH_MILLIS);
      case SHOTGUN_SHOT -> blaze(muzzle, EFFECT_CLASS + " " + SHOTGUN_CLASS, SHOTGUN_FLASH_MILLIS);
    }
  }

  public void shade(List<WallShade> shown) {
    while (shadePool.size() < shown.size()) {
      shadePool.add(addShadeTo(shades, SHADE_CLASS));
    }
    for (int index = 0; index < shadePool.size(); index++) {
      if (index < shown.size()) {
        WallShade shade = shown.get(index);
        placeShade(
            shadePool.get(index),
            (shade.centerShare() - shade.widthShare() / 2) * PERCENT,
            shade.widthShare() * PERCENT,
            (1 - shade.heightShare()) * PERCENT,
            shade.opacity(),
            (MIDDLE - shade.coreShare() / 2) * PERCENT,
            (MIDDLE + shade.coreShare() / 2) * PERCENT);
      } else {
        hide(shadePool.get(index));
      }
    }
  }

  public void glow(List<WindowGlow> shown) {
    while (windowPool.size() < shown.size()) {
      windowFloorPool.add(addShadeTo(windows, WINDOW_FLOOR_CLASS));
      windowPool.add(addShadeTo(windows, WINDOW_CLASS));
    }
    for (int index = 0; index < windowPool.size(); index++) {
      if (index < shown.size()) {
        WindowGlow glow = shown.get(index);
        double width = glow.rightShare() - glow.leftShare();
        double middle = (glow.leftShare() + glow.rightShare()) / 2;
        double floorWidth = width * FLOOR_WIDTH_PER_WINDOW_WIDTH;
        place(windowPool.get(index), glow.leftShare() * PERCENT, width * PERCENT, WINDOW_OPACITY);
        place(
            windowFloorPool.get(index),
            (middle - floorWidth / 2) * PERCENT,
            floorWidth * PERCENT,
            glow.floorOpacity());
      } else {
        hide(windowPool.get(index));
        hide(windowFloorPool.get(index));
      }
    }
  }

  public void flicker(TubeFlicker flicker) {
    int[] peakMillis = flicker.peaks().stream().mapToInt(peak -> (int) peak.value()).toArray();
    flash(
        tubes,
        TUBE_CLASS,
        (flicker.centerShare() - flicker.widthShare() / 2) * PERCENT,
        flicker.widthShare() * PERCENT,
        flicker.opacity(),
        peakMillis);
  }

  public void clear() {
    shade(List.of());
    glow(List.of());
    extinguish(tubes);
    reset(muzzle);
    reset(pulse);
    reset(vignette);
    reset(healVignette);
  }

  @JSBody(
      params = {"layer", "shadeClass"},
      script =
          """
          var shade = document.createElement('div');
          shade.className = shadeClass;
          shade.style.opacity = '0';
          layer.appendChild(shade);
          return shade;
          """)
  private static native HTMLElement addShadeTo(HTMLElement layer, String shadeClass);

  @JSBody(
      params = {"shade", "leftPercent", "widthPercent", "opacity"},
      script =
          """
          shade.style.left = leftPercent + '%';
          shade.style.width = widthPercent + '%';
          shade.style.opacity = String(opacity);
          """)
  private static native void place(
      HTMLElement shade, double leftPercent, double widthPercent, double opacity);

  @JSBody(
      params = {
        "shade",
        "leftPercent",
        "widthPercent",
        "topPercent",
        "opacity",
        "coreStartPercent",
        "coreEndPercent"
      },
      script =
          """
          shade.style.left = leftPercent + '%';
          shade.style.width = widthPercent + '%';
          shade.style.top = topPercent + '%';
          shade.style.opacity = String(opacity);
          shade.style.setProperty('--core-start', coreStartPercent + '%');
          shade.style.setProperty('--core-end', coreEndPercent + '%');
          """)
  private static native void placeShade(
      HTMLElement shade,
      double leftPercent,
      double widthPercent,
      double topPercent,
      double opacity,
      double coreStartPercent,
      double coreEndPercent);

  @JSBody(
      params = {"layer", "tubeClass", "leftPercent", "widthPercent", "opacity", "peakMillis"},
      script =
          """
          if (!layer.animate) { return; }
          var tube = document.createElement('div');
          tube.className = tubeClass;
          tube.style.left = leftPercent + '%';
          tube.style.width = widthPercent + '%';
          layer.appendChild(tube);
          var duration = peakMillis[peakMillis.length - 1] + 170;
          var keyframes = [{ opacity: 0, offset: 0 }];
          for (var index = 0; index < peakMillis.length; index++) {
            var peak = peakMillis[index];
            keyframes.push({ opacity: 0, offset: peak / duration });
            keyframes.push({ opacity: opacity, offset: (peak + 20) / duration });
            keyframes.push({ opacity: 0, offset: (peak + 170) / duration });
          }
          var flashing = tube.animate(keyframes, { duration: duration });
          flashing.onfinish = function () { tube.remove(); };
          flashing.oncancel = function () { tube.remove(); };
          """)
  private static native void flash(
      HTMLElement layer,
      String tubeClass,
      double leftPercent,
      double widthPercent,
      double opacity,
      int[] peakMillis);

  @JSBody(
      params = "layer",
      script =
          """
          while (layer.firstChild) {
            var tube = layer.firstChild;
            if (tube.getAnimations) {
              tube.getAnimations().forEach(function (running) { running.cancel(); });
            }
            tube.remove();
          }
          """)
  private static native void extinguish(HTMLElement layer);

  @JSBody(params = "shade", script = "shade.style.opacity = '0';")
  private static native void hide(HTMLElement shade);

  @JSBody(
      params = "element",
      script =
          """
          if (!element.animate) { return; }
          element.animate(
            [{ opacity: 0 }, { opacity: 0.35, offset: 0.2 }, { opacity: 0 }],
            { duration: 500 });
          """)
  private static native void beat(HTMLElement element);

  @JSBody(
      params = "element",
      script =
          """
          if (!element.animate) { return; }
          element.animate([{ opacity: 1 }, { opacity: 0 }], { duration: 1000, easing: 'ease-out' });
          """)
  private static native void fadeOut(HTMLElement element);

  @JSBody(
      params = {"element", "classes", "millis"},
      script =
          """
          element.className = classes;
          if (!element.animate) { return; }
          element.animate([{ opacity: 1 }, { opacity: 0 }], { duration: millis, easing: 'ease-out' });
          """)
  private static native void blaze(HTMLElement element, String classes, int millis);

  @JSBody(
      params = "element",
      script =
          """
          if (element.getAnimations) {
            element.getAnimations().forEach(function (running) { running.cancel(); });
          }
          element.style.opacity = '1';
          """)
  private static native void hold(HTMLElement element);

  @JSBody(
      params = "element",
      script =
          """
          if (element.getAnimations) {
            element.getAnimations().forEach(function (running) { running.cancel(); });
          }
          element.style.opacity = '';
          """)
  private static native void reset(HTMLElement element);
}
