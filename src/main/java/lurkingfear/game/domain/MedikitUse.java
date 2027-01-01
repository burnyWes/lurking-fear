package lurkingfear.game.domain;

import java.util.List;

public enum MedikitUse {
  HEALED,
  UNHURT,
  NONE_CARRIED;

  public List<SoundCue> cues() {
    return this == HEALED ? List.of(SoundCue.atListener(Sound.PLAYER_HEALED)) : List.of();
  }
}
