package lurkingfear.game.application;

import java.util.ArrayList;
import java.util.List;
import lurkingfear.game.domain.ColorScheme;
import lurkingfear.game.domain.Display;

final class RecordingDisplay implements Display {

  private final List<ColorScheme> shown = new ArrayList<>();

  @Override
  public void show(ColorScheme scheme) {
    shown.add(scheme);
  }

  List<ColorScheme> shown() {
    return List.copyOf(shown);
  }

  ColorScheme lastShown() {
    return shown.getLast();
  }
}
