package lurkingfear.game.infrastructure.audio;

import lurkingfear.game.domain.Music;

final class MusicFiles {

  private static final String FOLDER = "music/";

  private MusicFiles() {}

  static String fileOf(Music music) {
    return switch (music) {
      case MENU -> "menus/startmenu.wav";
      case BRIEFING, RESULTS -> "levels/briefing.wav";
      case TUTORIAL -> "levels/tutorial.m4a";
      case ARCADE -> "levels/arcade.m4a";
      case GAME_OVER -> "menus/gameover.m4a";
      case CUTE -> "cute/cute.m4a";
    };
  }

  static boolean playsFromBuffer(Music music) {
    return music == Music.MENU || music == Music.BRIEFING || music == Music.CUTE;
  }

  static String urlOf(Music music) {
    return FOLDER + fileOf(music);
  }
}
