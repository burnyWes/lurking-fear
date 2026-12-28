package lurkingfear.game.domain;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

public enum OptionsItem {
  BACK,
  SPEECH_RATE,
  SPEECH,
  EFFECTS,
  MUSIC,
  AIM_ASSIST,
  DIRECTIONS,
  VIBRATION,
  COLORS,
  MOOD;

  public static List<OptionsItem> fromLeftToRightOn(DevicePlatform platform) {
    return Arrays.stream(values()).filter(item -> item.isOfferedOn(platform)).toList();
  }

  public Optional<AudioChannel> channel() {
    return switch (this) {
      case BACK, SPEECH_RATE, AIM_ASSIST, DIRECTIONS, VIBRATION, COLORS, MOOD -> Optional.empty();
      case MUSIC -> Optional.of(AudioChannel.MUSIC);
      case SPEECH -> Optional.of(AudioChannel.SPEECH);
      case EFFECTS -> Optional.of(AudioChannel.EFFECTS);
    };
  }

  private boolean isOfferedOn(DevicePlatform platform) {
    return this != VIBRATION || platform.canVibrate();
  }
}
