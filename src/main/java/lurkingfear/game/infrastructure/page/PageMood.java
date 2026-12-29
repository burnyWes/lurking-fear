package lurkingfear.game.infrastructure.page;

import lurkingfear.game.domain.Mood;
import org.teavm.jso.JSBody;

public final class PageMood {

  static final String ATTRIBUTE = "data-mood";
  static final String CUTE = "cute";

  public void show(Mood mood) {
    switch (mood) {
      case SCARY -> remove(ATTRIBUTE);
      case CUTE -> apply(ATTRIBUTE, CUTE);
    }
  }

  @JSBody(
      params = {"attribute", "name"},
      script = "document.documentElement.setAttribute(attribute, name);")
  private static native void apply(String attribute, String name);

  @JSBody(params = "attribute", script = "document.documentElement.removeAttribute(attribute);")
  private static native void remove(String attribute);
}
