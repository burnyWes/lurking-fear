package lurkingfear.game.application;

import java.util.Optional;
import lurkingfear.game.domain.Button;
import lurkingfear.game.domain.ChannelSetting;
import lurkingfear.game.domain.GameSettings;
import lurkingfear.game.domain.OptionsItem;

final class ShownOptions {

  static final String HEADING = "Optionen";

  private static final String ON = "an";
  private static final String OFF = "aus";

  private ShownOptions() {}

  static Button buttonOf(OptionsItem item, GameSettings settings) {
    return new Button(SpokenOptions.nameOf(item), valueOf(item, settings));
  }

  static Optional<String> valueOf(OptionsItem item, GameSettings settings) {
    return switch (item) {
      case BACK -> Optional.empty();
      case SPEECH_RATE -> Optional.of(percent(settings.audio().speechRate().percent()));
      case VIBRATION -> Optional.of(onOrOff(settings.vibration()));
      case TURN_SPEED -> Optional.of(settings.turnSpeed().degreesPerSecond() + "°/s");
      case AIM_ASSIST -> Optional.of(SpokenOptions.adjectiveOf(settings.aimAssist()));
      case DIRECTIONS -> Optional.of(SpokenOptions.adjectiveOf(settings.directions()));
      case COLORS -> Optional.of(SpokenOptions.adjectiveOf(settings.colors()));
      case MOOD -> Optional.of(SpokenOptions.adjectiveOf(settings.mood()));
      case SPEECH, EFFECTS, MUSIC ->
          item.channel().map(channel -> volumeOf(settings.audio().settingOf(channel)));
    };
  }

  private static String volumeOf(ChannelSetting setting) {
    return setting.on() ? percent(setting.level().percent()) : OFF;
  }

  private static String onOrOff(boolean on) {
    return on ? ON : OFF;
  }

  private static String percent(int percent) {
    return percent + " %";
  }
}
