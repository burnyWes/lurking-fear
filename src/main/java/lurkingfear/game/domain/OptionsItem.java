package lurkingfear.game.domain;

import java.util.List;
import java.util.Optional;

public enum OptionsItem {
  BACK,
  SPEECH_RATE,
  SPEECH,
  EFFECTS,
  MUSIC;

  public static List<OptionsItem> fromLeftToRight() {
    return List.of(values());
  }

  public Optional<AudioChannel> channel() {
    return switch (this) {
      case BACK, SPEECH_RATE -> Optional.empty();
      case MUSIC -> Optional.of(AudioChannel.MUSIC);
      case SPEECH -> Optional.of(AudioChannel.SPEECH);
      case EFFECTS -> Optional.of(AudioChannel.EFFECTS);
    };
  }
}
