package lurkingfear.game.application;

import java.util.ArrayList;
import java.util.List;
import lurkingfear.game.domain.ColorScheme;
import lurkingfear.game.domain.Display;
import lurkingfear.game.domain.Screen;

final class RecordingDisplay implements Display {

  private final List<ColorScheme> shown = new ArrayList<>();
  private final List<Screen> screens = new ArrayList<>();

  @Override
  public void show(ColorScheme scheme) {
    shown.add(scheme);
  }

  @Override
  public void show(Screen screen) {
    screens.add(screen);
  }

  List<ColorScheme> shown() {
    return List.copyOf(shown);
  }

  ColorScheme lastShown() {
    return shown.getLast();
  }

  List<Screen> screens() {
    return List.copyOf(screens);
  }

  Screen lastScreen() {
    return screens.getLast();
  }
}
