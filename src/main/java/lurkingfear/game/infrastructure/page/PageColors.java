package lurkingfear.game.infrastructure.page;

import lurkingfear.game.domain.ColorScheme;
import lurkingfear.game.domain.Display;
import org.teavm.jso.JSBody;

public final class PageColors implements Display {

  static final String STORAGE_KEY = "lurking-fear.colors";
  static final String ATTRIBUTE = "data-colors";

  @Override
  public void show(ColorScheme scheme) {
    String name = nameOf(scheme);
    apply(ATTRIBUTE, name);
    store(STORAGE_KEY, name);
  }

  private static String nameOf(ColorScheme scheme) {
    return switch (scheme) {
      case NORMAL -> "normal";
      case INVERTED -> "inverted";
    };
  }

  @JSBody(
      params = {"attribute", "name"},
      script =
          "var root = document.documentElement;"
              + "root.setAttribute(attribute, name);"
              + "var themeColor = document.querySelector('meta[name=\"theme-color\"]');"
              + "if (themeColor) {"
              + "  themeColor.setAttribute('content',"
              + "    getComputedStyle(root).getPropertyValue('--surface').trim());"
              + "}")
  private static native void apply(String attribute, String name);

  @JSBody(
      params = {"key", "value"},
      script = "try { localStorage.setItem(key, value); } catch (e) {}")
  private static native void store(String key, String value);
}
