package lurkingfear.game.application;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import lurkingfear.game.domain.ColorScheme;
import lurkingfear.game.domain.Display;
import lurkingfear.game.domain.Flash;
import lurkingfear.game.domain.MapPicture;
import lurkingfear.game.domain.Mood;
import lurkingfear.game.domain.Screen;
import lurkingfear.game.domain.TubeFlicker;
import lurkingfear.game.domain.Turn;
import lurkingfear.game.domain.WallShade;
import lurkingfear.game.domain.WindowGlow;

final class RecordingDisplay implements Display {

  private record ShownScreen(Screen screen, Optional<Turn> slide) {}

  private final List<ColorScheme> shown = new ArrayList<>();
  private final List<ShownScreen> screens = new ArrayList<>();
  private final List<Flash> flashes = new ArrayList<>();
  private final List<MapPicture> redrawn = new ArrayList<>();
  private List<WallShade> shades = List.of();
  private final List<TubeFlicker> flickers = new ArrayList<>();
  private List<WindowGlow> glows = List.of();
  private Optional<Mood> mood = Optional.empty();

  @Override
  public void show(ColorScheme scheme) {
    shown.add(scheme);
  }

  @Override
  public void show(Mood shownMood) {
    mood = Optional.of(shownMood);
  }

  @Override
  public void show(Screen screen) {
    screens.add(new ShownScreen(screen, Optional.empty()));
  }

  @Override
  public void slide(Screen screen, Turn turn) {
    screens.add(new ShownScreen(screen, Optional.of(turn)));
  }

  @Override
  public void flash(Flash flash) {
    flashes.add(flash);
  }

  @Override
  public void redraw(MapPicture picture) {
    redrawn.add(picture);
  }

  @Override
  public void shade(List<WallShade> shades) {
    this.shades = List.copyOf(shades);
  }

  @Override
  public void flicker(TubeFlicker flicker) {
    flickers.add(flicker);
  }

  List<TubeFlicker> flickers() {
    return List.copyOf(flickers);
  }

  @Override
  public void glow(List<WindowGlow> glows) {
    this.glows = List.copyOf(glows);
  }

  List<WindowGlow> glows() {
    return glows;
  }

  Optional<Mood> mood() {
    return mood;
  }

  List<WallShade> shades() {
    return shades;
  }

  List<MapPicture> redrawn() {
    return List.copyOf(redrawn);
  }

  List<Flash> flashes() {
    return List.copyOf(flashes);
  }

  List<ColorScheme> shown() {
    return List.copyOf(shown);
  }

  ColorScheme lastShown() {
    return shown.getLast();
  }

  List<Screen> screens() {
    return screens.stream().map(ShownScreen::screen).toList();
  }

  Screen lastScreen() {
    return screens.getLast().screen();
  }

  Optional<Turn> lastSlide() {
    return screens.getLast().slide();
  }
}
