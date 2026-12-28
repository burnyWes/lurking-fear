package lurkingfear.game.application;

import lurkingfear.game.domain.AimAssistLevel;
import lurkingfear.game.domain.AimAssistSetting;
import lurkingfear.game.domain.Announcement;
import lurkingfear.game.domain.AudioChannel;
import lurkingfear.game.domain.AudioSettings;
import lurkingfear.game.domain.ChannelSetting;
import lurkingfear.game.domain.ColorScheme;
import lurkingfear.game.domain.DirectionStyle;
import lurkingfear.game.domain.GameSettings;
import lurkingfear.game.domain.Mood;
import lurkingfear.game.domain.OptionsItem;
import lurkingfear.game.domain.SpeechRate;
import lurkingfear.game.domain.Volume;

final class SpokenOptions {

  static final String TITLE = "Optionen.";
  static final String SPEECH_ALWAYS_ON = "Die Sprache lässt sich nicht ausschalten.";

  private static final String HOW_TO_SWITCH = "Tippe zum Ein- und Ausschalten.";
  private static final String HOW_TO_TOGGLE = "Tippe zum Umschalten.";
  private static final Announcement HOW_TO_CHANGE_VOLUME =
      Announcement.of("Wische nach rechts für lauter,", "nach links für leiser.");

  private SpokenOptions() {}

  static String nameOf(OptionsItem item) {
    return switch (item) {
      case BACK -> "Zurück";
      case SPEECH_RATE -> "Sprechtempo";
      case SPEECH -> "Sprachlautstärke";
      case EFFECTS -> "Effektlautstärke";
      case MUSIC -> "Musiklautstärke";
      case AIM_ASSIST -> "Zielhilfe";
      case DIRECTIONS -> "Richtungen";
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
      case AIM_ASSIST -> nameOf(item) + " " + adjectiveOf(settings.aimAssist()) + ".";
      case DIRECTIONS -> nameOf(item) + " " + adjectiveOf(settings.directions()) + ".";
      case COLORS -> nameOf(item) + " " + adjectiveOf(settings.colors()) + ".";
      case MOOD -> nameOf(item) + " " + adjectiveOf(settings.mood()) + ".";
      case BACK, SPEECH, EFFECTS, MUSIC ->
          item.channel()
              .map(channel -> nameOf(item) + stateOf(channel, settings.audio()))
              .orElse(nameOf(item) + ".");
    };
  }

  static Announcement hintFor(OptionsItem item, OptionsOrigin origin) {
    return switch (item) {
      case BACK -> new Announcement(howToReturnTo(origin));
      case SPEECH_RATE ->
          Announcement.of(
              "Tippe, um auf 100 Prozent zurückzusetzen.",
              "Wische nach rechts für schneller,",
              "nach links für langsamer.");
      case MUSIC, EFFECTS -> new Announcement(HOW_TO_SWITCH).then(HOW_TO_CHANGE_VOLUME);
      case VIBRATION -> new Announcement(HOW_TO_SWITCH);
      case AIM_ASSIST ->
          Announcement.of(
              HOW_TO_SWITCH,
              "Wische nach rechts für mehr,",
              "nach links für weniger Zielhilfe.",
              "Bei Treffer hörst du einen tiefen Ton, sobald dein Schuss treffen würde,",
              "bei kritisch einen hohen, sobald er kritisch treffen würde.",
              "Verlässt du das Ziel, folgt jeweils ein zweiter Ton.");
      case SPEECH -> HOW_TO_CHANGE_VOLUME;
      case DIRECTIONS ->
          Announcement.of(
              HOW_TO_TOGGLE,
              "Wische nach links für relativ,",
              "nach rechts für Himmelsrichtungen.",
              "Die Richtungen gelten für die Umgebungsansage in der Pause.");
      case COLORS ->
          Announcement.of(
              HOW_TO_TOGGLE, "Wische nach links für invertiert,", "nach rechts für normal.");
      case MOOD ->
          Announcement.of(
              HOW_TO_TOGGLE, "Wische nach links für niedlich,", "nach rechts für gruselig.");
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

  static String directionsLimit(DirectionStyle directions) {
    return nameOf(OptionsItem.DIRECTIONS)
        + " "
        + adjectiveOf(directions)
        + ", "
        + switch (directions) {
          case COMPASS -> "weiter rechts";
          case RELATIVE -> "weiter links";
        }
        + " geht nicht.";
  }

  static String aimAssistLimit(AimAssistSetting aimAssist) {
    return nameOf(OptionsItem.AIM_ASSIST)
        + " "
        + adjectiveOf(aimAssist)
        + ", "
        + (aimAssist.on() ? "mehr" : "weniger")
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

  static String adjectiveOf(Mood mood) {
    return switch (mood) {
      case SCARY -> "gruselig";
      case CUTE -> "niedlich";
    };
  }

  static String adjectiveOf(AimAssistSetting aimAssist) {
    return aimAssist.on() ? nameOf(aimAssist.level()) : "aus";
  }

  private static String nameOf(AimAssistLevel level) {
    return switch (level) {
      case CRITICAL -> "kritisch";
      case HIT -> "Treffer";
      case HIT_AND_CRITICAL -> "Treffer und kritisch";
    };
  }

  static String adjectiveOf(DirectionStyle directions) {
    return switch (directions) {
      case COMPASS -> "Himmelsrichtungen";
      case RELATIVE -> "relativ";
    };
  }

  static String adjectiveOf(ColorScheme colors) {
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
