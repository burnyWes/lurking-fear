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

  static final String TURN_SPEED_LIMIT_FASTER = "Schneller geht es nicht.";
  static final String TURN_SPEED_LIMIT_SLOWER = "Langsamer geht es nicht.";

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
      case TURN_SPEED -> "Drehtempo";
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
      case TURN_SPEED ->
          nameOf(item)
              + " "
              + settings.turnSpeed().degreesPerSecond()
              + " Grad pro Sekunde, schnell "
              + settings.turnSpeed().fastDegreesPerSecond()
              + ".";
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

  static Announcement hintFor(OptionsItem item, OptionsOrigin origin, ControlScheme controls) {
    String switching =
        controls.either("Tippe zum Ein- und Ausschalten.", "Enter schaltet ein und aus.");
    String toggling = controls.either("Tippe zum Umschalten.", "Enter schaltet um.");
    String raising = controls.either("Wische nach rechts für", "Pfeil hoch für");
    String lowering = controls.either("nach links für", "Pfeil runter für");
    String loweringFirst = controls.either("Wische nach links für", "Pfeil runter für");
    String raisingSecond = controls.either("nach rechts für", "Pfeil hoch für");
    Announcement changingVolume = Announcement.of(raising + " lauter,", lowering + " leiser.");
    return switch (item) {
      case BACK -> new Announcement(howToReturnTo(origin, controls));
      case SPEECH_RATE ->
          Announcement.of(
              controls.either(
                  "Tippe, um auf 100 Prozent zurückzusetzen.",
                  "Enter setzt auf 100 Prozent zurück."),
              raising + " schneller,",
              lowering + " langsamer.");
      case MUSIC, EFFECTS -> new Announcement(switching).then(changingVolume);
      case VIBRATION -> new Announcement(switching);
      case TURN_SPEED ->
          Announcement.of(
              raising + " schneller,",
              lowering + " langsamer,",
              controls.either("tippe", "Enter") + " setzt auf 90 zurück.");
      case AIM_ASSIST ->
          Announcement.of(
              switching,
              raising + " mehr,",
              lowering + " weniger Zielhilfe.",
              "Bei Treffer hörst du einen tiefen Ton, sobald dein Schuss treffen würde,",
              "bei kritisch einen hohen, sobald er kritisch treffen würde.",
              "Verlässt du das Ziel, folgt jeweils ein zweiter Ton.");
      case SPEECH -> changingVolume;
      case DIRECTIONS ->
          Announcement.of(
              toggling,
              loweringFirst + " relativ,",
              raisingSecond + " Himmelsrichtungen.",
              "Die Richtungen gelten für die Umgebungsansage in der Pause.");
      case COLORS ->
          Announcement.of(toggling, loweringFirst + " invertiert,", raisingSecond + " normal.");
      case MOOD ->
          Announcement.of(toggling, loweringFirst + " niedlich,", raisingSecond + " gruselig.");
    };
  }

  private static String howToReturnTo(OptionsOrigin origin, ControlScheme controls) {
    String destination =
        switch (origin) {
          case MAIN_MENU -> "zum Hauptmenü";
          case PAUSE -> "zur Pause";
        };
    return controls.either(
        "Tippe, um " + destination + " zurückzukehren.",
        "Enter oder Escape kehrt " + destination + " zurück.");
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
