package lurkingfear.game.domain;

import java.util.List;

public interface Display {

  void show(ColorScheme scheme);

  void show(Mood mood);

  void show(Screen screen);

  void slide(Screen screen, Turn turn);

  void flash(Flash flash);

  void redraw(MapPicture picture);

  void shade(List<WallShade> shades);

  void flicker(TubeFlicker flicker);

  void glow(List<WindowGlow> glows);
}
