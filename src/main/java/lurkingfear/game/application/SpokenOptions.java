package lurkingfear.game.application;

import lurkingfear.game.domain.AudioChannel;
import lurkingfear.game.domain.AudioSettings;
import lurkingfear.game.domain.ChannelSetting;
import lurkingfear.game.domain.OptionsItem;
import lurkingfear.game.domain.SpeechRate;
import lurkingfear.game.domain.Volume;

final class SpokenOptions {

  static final String TITLE = "Optionen.";
  static final String SPEECH_ALWAYS_ON = "Die Sprache lässt sich nicht ausschalten.";

  private static final String HOW_TO_CHANGE_VOLUME =
      "Wische nach rechts für lauter, nach links für leiser.";

  private SpokenOptions() {}

  static String nameOf(OptionsItem item) {
    return switch (item) {
      case BACK -> "Zurück";
      case SPEECH_RATE -> "Sprechtempo";
      case SPEECH -> "Sprachlautstärke";
      case EFFECTS -> "Effektlautstärke";
      case MUSIC -> "Musiklautstärke";
    };
  }

  static String stateOf(OptionsItem item, AudioSettings settings) {
    if (item == OptionsItem.SPEECH_RATE) {
      return nameOf(item) + " " + percent(settings.speechRate().percent()) + ".";
    }
    return item.channel()
        .map(channel -> nameOf(item) + stateOf(channel, settings))
        .orElse(nameOf(item) + ".");
  }

  static String hintFor(OptionsItem item) {
    return switch (item) {
      case BACK -> "Tippe, um zum Hauptmenü zurückzukehren.";
      case SPEECH_RATE ->
          "Tippe, um auf 100 Prozent zurückzusetzen. Wische nach rechts für schneller, nach"
              + " links für langsamer.";
      case MUSIC, EFFECTS -> "Tippe zum Ein- und Ausschalten. " + HOW_TO_CHANGE_VOLUME;
      case SPEECH -> HOW_TO_CHANGE_VOLUME;
    };
  }

  static String louderLimit(Volume volume) {
    return percent(volume.percent()) + ", lauter geht nicht.";
  }

  static String quieterLimit(Volume volume) {
    return percent(volume.percent()) + ", leiser geht nicht.";
  }

  static String fasterLimit(SpeechRate rate) {
    return percent(rate.percent()) + ", schneller geht nicht.";
  }

  static String slowerLimit(SpeechRate rate) {
    return percent(rate.percent()) + ", langsamer geht nicht.";
  }

  private static String stateOf(AudioChannel channel, AudioSettings settings) {
    ChannelSetting setting = settings.settingOf(channel);
    String switched = settings.canSwitchOff(channel) ? (setting.on() ? " an," : " aus,") : "";
    return switched + " " + percent(setting.level().percent()) + ".";
  }

  private static String percent(int percent) {
    return percent + " Prozent";
  }
}
