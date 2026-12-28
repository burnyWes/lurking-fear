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
  TURN_SPEED,
  VIBRATION,
  COLORS,
  MOOD;

  public static List<OptionsItem> fromLeftToRightOn(DevicePlatform platform) {
    return Arrays.stream(values()).filter(item -> item.isOfferedOn(platform)).toList();
  }

  public Optional<AudioChannel> channel() {
    return switch (this) {
      case BACK, SPEECH_RATE, AIM_ASSIST, DIRECTIONS, TURN_SPEED, VIBRATION, COLORS, MOOD ->
          Optional.empty();
      case MUSIC -> Optional.of(AudioChannel.MUSIC);
      case SPEECH -> Optional.of(AudioChannel.SPEECH);
      case EFFECTS -> Optional.of(AudioChannel.EFFECTS);
    };
  }

  private boolean isOfferedOn(DevicePlatform platform) {
    return switch (this) {
      case VIBRATION -> platform.canVibrate();
      case TURN_SPEED -> platform.usesKeyboard();
      case BACK, SPEECH_RATE, SPEECH, EFFECTS, MUSIC, AIM_ASSIST, DIRECTIONS, COLORS, MOOD -> true;
    };
  }
}
