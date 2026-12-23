package lurkingfear.game.infrastructure.audio;

import lurkingfear.game.domain.Music;

final class MusicFiles {

  private static final String FOLDER = "music/";

  private MusicFiles() {}

  static String fileOf(Music music) {
    return switch (music) {
      case MENU -> "menus/startmenu.m4a";
      case TUTORIAL -> "levels/tutorial.m4a";
      case ARCADE -> "levels/arcade.m4a";
      case GAME_OVER -> "menus/gameover.m4a";
    };
  }

  static String urlOf(Music music) {
    return FOLDER + fileOf(music);
  }
}
