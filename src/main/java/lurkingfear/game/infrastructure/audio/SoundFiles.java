package lurkingfear.game.infrastructure.audio;

import lurkingfear.game.domain.Sound;

final class SoundFiles {

  private static final String FOLDER = "sounds/";

  private SoundFiles() {}

  static String fileOf(Sound sound) {
    return switch (sound) {
      case ZOMBIE_SHUFFLE_1 -> "zombie-shuffle-01.wav";
      case ZOMBIE_SHUFFLE_2 -> "zombie-shuffle-02.wav";
      case ZOMBIE_MOAN_1 -> "zombie-moan-01.wav";
      case ZOMBIE_MOAN_2 -> "zombie-moan-02.wav";
      case ZOMBIE_MOAN_3 -> "zombie-moan-03.wav";
      case ZOMBIE_MOAN_4 -> "zombie-moan-04.wav";
      case BODY_IMPACT -> "bullet-impact-body.wav";
      case HEADSHOT -> "zombie-headshot.wav";
      case ZOMBIE_DEATH -> "zombie-death.wav";
      case WALL_IMPACT -> "bullet-impact-concrete.wav";
      case PISTOL_SHOT -> "beretta-shoot.wav";
      case PISTOL_EMPTY -> "beretta-empty.wav";
      case PISTOL_RELOAD -> "reload.wav";
      case MENU_SELECT -> "menu-select.wav";
      case MENU_UNSELECT -> "menu-unselect.wav";
      case MENU_CONFIRM -> "menu-confirm.wav";
    };
  }

  static String urlOf(Sound sound) {
    return FOLDER + fileOf(sound);
  }
}
