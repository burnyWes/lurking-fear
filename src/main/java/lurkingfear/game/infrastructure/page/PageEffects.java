package lurkingfear.game.infrastructure.page;

import java.util.ArrayList;
import java.util.List;
import lurkingfear.game.domain.Flash;
import lurkingfear.game.domain.WallShade;
import org.teavm.jso.JSBody;
import org.teavm.jso.dom.html.HTMLDocument;
import org.teavm.jso.dom.html.HTMLElement;

public final class PageEffects {

  static final String SHADES_ID = "shades";
  static final String MUZZLE_ID = "muzzle";
  static final String PULSE_ID = "pulse";
  static final String VIGNETTE_ID = "vignette";
  static final String EFFECT_CLASS = "effect";
  static final String SHADE_CLASS = "shade";
  static final String PISTOL_CLASS = "pistol";
  static final String SHOTGUN_CLASS = "shotgun";

  private static final int PISTOL_FLASH_MILLIS = 150;
  private static final int SHOTGUN_FLASH_MILLIS = 300;

  private static final double PERCENT = 100;

  private final HTMLElement shades;
  private final List<HTMLElement> shadePool = new ArrayList<>();
  private final HTMLElement muzzle;
  private final HTMLElement pulse;
  private final HTMLElement vignette;

  private PageEffects(
      HTMLElement shades, HTMLElement muzzle, HTMLElement pulse, HTMLElement vignette) {
    this.shades = shades;
    this.muzzle = muzzle;
    this.pulse = pulse;
    this.vignette = vignette;
  }

  public static PageEffects current() {
    HTMLDocument document = HTMLDocument.current();
    return new PageEffects(
        document.getElementById(SHADES_ID),
        document.getElementById(MUZZLE_ID),
        document.getElementById(PULSE_ID),
        document.getElementById(VIGNETTE_ID));
  }

  public void flash(Flash flash) {
    switch (flash) {
      case HEARTBEAT -> beat(pulse);
      case HIT -> fadeOut(vignette);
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
        place(
            shadePool.get(index),
            (shade.centerShare() - shade.widthShare() / 2) * PERCENT,
            shade.widthShare() * PERCENT,
            shade.opacity());
      } else {
        hide(shadePool.get(index));
      }
    }
  }

  public void clear() {
    shade(List.of());
    reset(muzzle);
    reset(pulse);
    reset(vignette);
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
