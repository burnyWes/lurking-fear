package lurkingfear.game.infrastructure.page;

import lurkingfear.game.domain.ColorScheme;
import lurkingfear.game.domain.Display;
import lurkingfear.game.domain.Screen;

public final class PageDisplay implements Display {

  private final PageColors colors;
  private final PageScreen screen;

  public PageDisplay(PageColors colors, PageScreen screen) {
    this.colors = colors;
    this.screen = screen;
  }

  @Override
  public void show(ColorScheme scheme) {
    colors.show(scheme);
  }

  @Override
  public void show(Screen shown) {
    screen.show(shown);
  }
}
