package lurkingfear.game.infrastructure.page;

import java.util.List;
import lurkingfear.game.domain.ColorScheme;
import lurkingfear.game.domain.Display;
import lurkingfear.game.domain.Flash;
import lurkingfear.game.domain.MapPicture;
import lurkingfear.game.domain.Mood;
import lurkingfear.game.domain.RoundScreen;
import lurkingfear.game.domain.Screen;
import lurkingfear.game.domain.TubeFlicker;
import lurkingfear.game.domain.Turn;
import lurkingfear.game.domain.WallShade;
import lurkingfear.game.domain.WindowGlow;

public final class PageDisplay implements Display {

  private final PageColors colors;
  private final PageMood mood;
  private final PageScreen screen;
  private final PageEffects effects;

  public PageDisplay(PageColors colors, PageMood mood, PageScreen screen, PageEffects effects) {
    this.colors = colors;
    this.mood = mood;
    this.screen = screen;
    this.effects = effects;
  }

  @Override
  public void show(ColorScheme scheme) {
    colors.show(scheme);
  }

  @Override
  public void show(Mood shown) {
    mood.show(shown);
  }

  @Override
  public void show(Screen shown) {
    clearEffectsLeaving(shown);
    screen.show(shown);
  }

  @Override
  public void slide(Screen shown, Turn turn) {
    clearEffectsLeaving(shown);
    screen.slide(shown, turn);
  }

  @Override
  public void flash(Flash flash) {
    effects.flash(flash);
  }

  @Override
  public void redraw(MapPicture picture) {
    screen.redraw(picture);
  }

  @Override
  public void shade(List<WallShade> shades) {
    effects.shade(shades);
  }

  @Override
  public void flicker(TubeFlicker flicker) {
    effects.flicker(flicker);
  }

  @Override
  public void glow(List<WindowGlow> glows) {
    effects.glow(glows);
  }

  private void clearEffectsLeaving(Screen shown) {
    if (!(shown instanceof RoundScreen)) {
      effects.clear();
    }
  }
}
