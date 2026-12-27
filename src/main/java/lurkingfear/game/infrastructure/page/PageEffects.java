package lurkingfear.game.infrastructure.page;

import lurkingfear.game.domain.Flash;
import org.teavm.jso.JSBody;
import org.teavm.jso.dom.html.HTMLDocument;
import org.teavm.jso.dom.html.HTMLElement;

public final class PageEffects {

  static final String PULSE_ID = "pulse";
  static final String VIGNETTE_ID = "vignette";
  static final String EFFECT_CLASS = "effect";

  private final HTMLElement pulse;
  private final HTMLElement vignette;

  private PageEffects(HTMLElement pulse, HTMLElement vignette) {
    this.pulse = pulse;
    this.vignette = vignette;
  }

  public static PageEffects current() {
    HTMLDocument document = HTMLDocument.current();
    return new PageEffects(document.getElementById(PULSE_ID), document.getElementById(VIGNETTE_ID));
  }

  public void flash(Flash flash) {
    switch (flash) {
      case HEARTBEAT -> beat(pulse);
      case HIT -> fadeOut(vignette);
      case DEATH -> hold(vignette);
    }
  }

  public void clear() {
    reset(pulse);
    reset(vignette);
  }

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
