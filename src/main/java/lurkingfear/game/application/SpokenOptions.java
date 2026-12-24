package lurkingfear.game.application;

import lurkingfear.game.domain.AudioChannel;
import lurkingfear.game.domain.AudioSettings;
import lurkingfear.game.domain.ChannelSetting;
import lurkingfear.game.domain.ColorScheme;
import lurkingfear.game.domain.GameSettings;
import lurkingfear.game.domain.Mood;
import lurkingfear.game.domain.OptionsItem;
import lurkingfear.game.domain.SpeechRate;
import lurkingfear.game.domain.Volume;

final class SpokenOptions {

  static final String TITLE = "Optionen.";
  static final String SPEECH_ALWAYS_ON = "Die Sprache lässt sich nicht ausschalten.";

  private static final String HOW_TO_SWITCH = "Tippe zum Ein- und Ausschalten.";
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
      case AIM_ASSIST -> "Zielhilfe";
      case VIBRATION -> "Vibration";
      case COLORS -> "Farben";
      case MOOD -> "Stimmung";
    };
  }

  static String stateOf(OptionsItem item, GameSettings settings) {
    return switch (item) {
      case SPEECH_RATE ->
          nameOf(item) + " " + percent(settings.audio().speechRate().percent()) + ".";
      case VIBRATION -> nameOf(item) + switchedOnOrOff(settings.vibration());
      case AIM_ASSIST -> nameOf(item) + switchedOnOrOff(settings.aimAssist());
      case COLORS -> nameOf(item) + " " + adjectiveOf(settings.colors()) + ".";
      case MOOD -> nameOf(item) + " " + adjectiveOf(settings.mood()) + ".";
      case BACK, SPEECH, EFFECTS, MUSIC ->
          item.channel()
              .map(channel -> nameOf(item) + stateOf(channel, settings.audio()))
              .orElse(nameOf(item) + ".");
    };
  }

  static String hintFor(OptionsItem item, OptionsOrigin origin) {
    return switch (item) {
      case BACK -> howToReturnTo(origin);
      case SPEECH_RATE ->
          "Tippe, um auf 100 Prozent zurückzusetzen. Wische nach rechts für schneller, nach"
              + " links für langsamer.";
      case MUSIC, EFFECTS -> HOW_TO_SWITCH + " " + HOW_TO_CHANGE_VOLUME;
      case VIBRATION -> HOW_TO_SWITCH;
      case AIM_ASSIST ->
          HOW_TO_SWITCH
              + " Ist sie an, hörst du einen Ton, sobald dein nächster Schuss kritisch treffen"
              + " würde, und einen zweiten, wenn du dieses Fenster wieder verlässt.";
      case SPEECH -> HOW_TO_CHANGE_VOLUME;
      case COLORS ->
          "Tippe zum Umschalten. Wische nach links für invertiert, nach rechts für normal.";
      case MOOD ->
          "Tippe zum Umschalten. Wische nach links für niedlich, nach rechts für gruselig.";
    };
  }

  private static String howToReturnTo(OptionsOrigin origin) {
    return switch (origin) {
      case MAIN_MENU -> "Tippe, um zum Hauptmenü zurückzukehren.";
      case PAUSE -> "Tippe, um zur Pause zurückzukehren.";
    };
  }

  static String moodLimit(Mood mood) {
    return nameOf(OptionsItem.MOOD)
        + " "
        + adjectiveOf(mood)
        + ", "
        + switch (mood) {
          case SCARY -> "gruseliger";
          case CUTE -> "niedlicher";
        }
        + " geht nicht.";
  }

  static String colorsLimit(ColorScheme colors) {
    return nameOf(OptionsItem.COLORS)
        + " "
        + adjectiveOf(colors)
        + ", "
        + switch (colors) {
          case NORMAL -> "normaler";
          case INVERTED -> "invertierter";
        }
        + " geht nicht.";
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

  private static String adjectiveOf(Mood mood) {
    return switch (mood) {
      case SCARY -> "gruselig";
      case CUTE -> "niedlich";
    };
  }

  private static String adjectiveOf(ColorScheme colors) {
    return switch (colors) {
      case NORMAL -> "normal";
      case INVERTED -> "invertiert";
    };
  }

  private static String switchedOnOrOff(boolean on) {
    return on ? " an." : " aus.";
  }

  private static String percent(int percent) {
    return percent + " Prozent";
  }
}
