package lurkingfear.game.infrastructure.settings;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import lurkingfear.game.domain.AimAssistLevel;
import lurkingfear.game.domain.AimAssistSetting;
import lurkingfear.game.domain.AudioSettings;
import lurkingfear.game.domain.ChannelSetting;
import lurkingfear.game.domain.ColorScheme;
import lurkingfear.game.domain.DirectionStyle;
import lurkingfear.game.domain.GameSettings;
import lurkingfear.game.domain.Mood;
import lurkingfear.game.domain.SpeechRate;
import lurkingfear.game.domain.TurnSpeed;
import lurkingfear.game.domain.Volume;

final class SettingsFormat {

  private static final String MUSIC = "music";
  private static final String SPEECH = "speech";
  private static final String EFFECTS = "effects";
  private static final String RATE = "rate";
  private static final String VIBRATION = "vibration";
  private static final String AIM_ASSIST = "aimassist";
  private static final String CRITICAL = "critical";
  private static final String HIT = "hit";
  private static final String HIT_AND_CRITICAL = "hitandcritical";
  private static final String MOOD = "mood";
  private static final String SCARY = "scary";
  private static final String CUTE = "cute";
  private static final String COLORS = "colors";
  private static final String NORMAL = "normal";
  private static final String INVERTED = "inverted";
  private static final String DIRECTIONS = "directions";
  private static final String COMPASS = "compass";
  private static final String RELATIVE = "relative";
  private static final String TURN = "turn";
  private static final String ON = "on";
  private static final String OFF = "off";

  private SettingsFormat() {}

  static String write(GameSettings settings) {
    return write(settings.audio())
        + ";"
        + VIBRATION
        + "="
        + onOrOff(settings.vibration())
        + ";"
        + AIM_ASSIST
        + "="
        + write(settings.aimAssist())
        + ";"
        + MOOD
        + "="
        + nameOf(settings.mood())
        + ";"
        + COLORS
        + "="
        + nameOf(settings.colors())
        + ";"
        + DIRECTIONS
        + "="
        + nameOf(settings.directions())
        + ";"
        + TURN
        + "="
        + settings.turnSpeed().degreesPerSecond();
  }

  static Optional<GameSettings> read(String text) {
    try {
      Map<String, String> fields = fieldsOf(text);
      return Optional.of(
          new GameSettings(
              audioOf(fields),
              vibrationOf(fields),
              aimAssistOf(fields),
              moodOf(fields),
              colorsOf(fields),
              directionsOf(fields),
              turnSpeedOf(fields)));
    } catch (IllegalArgumentException invalid) {
      return Optional.empty();
    }
  }

  private static String write(AudioSettings settings) {
    return MUSIC
        + "="
        + switchable(settings.music())
        + ";"
        + SPEECH
        + "="
        + settings.speech().level().percent()
        + ";"
        + EFFECTS
        + "="
        + switchable(settings.effects())
        + ";"
        + RATE
        + "="
        + settings.speechRate().percent();
  }

  private static AudioSettings audioOf(Map<String, String> fields) {
    return new AudioSettings(
        readSwitchable(fieldOf(fields, MUSIC)),
        new ChannelSetting(true, volumeOf(fieldOf(fields, SPEECH))),
        readSwitchable(fieldOf(fields, EFFECTS)),
        speechRateOf(fields));
  }

  private static boolean vibrationOf(Map<String, String> fields) {
    String state = fields.get(VIBRATION);
    return state == null || isOn(state);
  }

  private static String write(AimAssistSetting setting) {
    return onOrOff(setting.on()) + ":" + nameOf(setting.level());
  }

  private static AimAssistSetting aimAssistOf(Map<String, String> fields) {
    String value = fields.get(AIM_ASSIST);
    if (value == null) {
      return AimAssistSetting.defaults();
    }
    String[] stateAndLevel = value.split(":", -1);
    return switch (stateAndLevel.length) {
      case 1 -> new AimAssistSetting(isOn(value), AimAssistLevel.CRITICAL);
      case 2 -> new AimAssistSetting(isOn(stateAndLevel[0]), aimAssistLevelOf(stateAndLevel[1]));
      default -> throw new IllegalArgumentException("not an aim assist setting: " + value);
    };
  }

  private static AimAssistLevel aimAssistLevelOf(String name) {
    return switch (name) {
      case CRITICAL -> AimAssistLevel.CRITICAL;
      case HIT -> AimAssistLevel.HIT;
      case HIT_AND_CRITICAL -> AimAssistLevel.HIT_AND_CRITICAL;
      default -> throw new IllegalArgumentException("no aim assist level: " + name);
    };
  }

  private static String nameOf(AimAssistLevel level) {
    return switch (level) {
      case CRITICAL -> CRITICAL;
      case HIT -> HIT;
      case HIT_AND_CRITICAL -> HIT_AND_CRITICAL;
    };
  }

  private static Mood moodOf(Map<String, String> fields) {
    String name = fields.get(MOOD);
    if (name == null) {
      return Mood.SCARY;
    }
    return switch (name) {
      case SCARY -> Mood.SCARY;
      case CUTE -> Mood.CUTE;
      default -> throw new IllegalArgumentException("neither scary nor cute: " + name);
    };
  }

  private static String nameOf(Mood mood) {
    return switch (mood) {
      case SCARY -> SCARY;
      case CUTE -> CUTE;
    };
  }

  private static ColorScheme colorsOf(Map<String, String> fields) {
    String name = fields.get(COLORS);
    if (name == null) {
      return ColorScheme.NORMAL;
    }
    return switch (name) {
      case NORMAL -> ColorScheme.NORMAL;
      case INVERTED -> ColorScheme.INVERTED;
      default -> throw new IllegalArgumentException("neither normal nor inverted: " + name);
    };
  }

  private static String nameOf(ColorScheme colors) {
    return switch (colors) {
      case NORMAL -> NORMAL;
      case INVERTED -> INVERTED;
    };
  }

  private static DirectionStyle directionsOf(Map<String, String> fields) {
    String name = fields.get(DIRECTIONS);
    if (name == null) {
      return DirectionStyle.COMPASS;
    }
    return switch (name) {
      case COMPASS -> DirectionStyle.COMPASS;
      case RELATIVE -> DirectionStyle.RELATIVE;
      default -> throw new IllegalArgumentException("neither compass nor relative: " + name);
    };
  }

  private static String nameOf(DirectionStyle directions) {
    return switch (directions) {
      case COMPASS -> COMPASS;
      case RELATIVE -> RELATIVE;
    };
  }

  private static TurnSpeed turnSpeedOf(Map<String, String> fields) {
    String degreesPerSecond = fields.get(TURN);
    if (degreesPerSecond == null) {
      return TurnSpeed.standard();
    }
    try {
      return new TurnSpeed(Integer.parseInt(degreesPerSecond));
    } catch (IllegalArgumentException invalid) {
      return TurnSpeed.standard();
    }
  }

  private static String switchable(ChannelSetting setting) {
    return onOrOff(setting.on()) + ":" + setting.level().percent();
  }

  private static String onOrOff(boolean on) {
    return on ? ON : OFF;
  }

  private static Map<String, String> fieldsOf(String text) {
    Map<String, String> fields = new HashMap<>();
    for (String field : text.split(";")) {
      String[] keyAndValue = field.split("=", -1);
      if (keyAndValue.length != 2) {
        throw new IllegalArgumentException("not a field: " + field);
      }
      fields.put(keyAndValue[0], keyAndValue[1]);
    }
    return fields;
  }

  private static String fieldOf(Map<String, String> fields, String key) {
    String value = fields.get(key);
    if (value == null) {
      throw new IllegalArgumentException("missing field: " + key);
    }
    return value;
  }

  private static SpeechRate speechRateOf(Map<String, String> fields) {
    String percent = fields.get(RATE);
    return percent == null ? SpeechRate.NORMAL : new SpeechRate(Integer.parseInt(percent));
  }

  private static ChannelSetting readSwitchable(String value) {
    String[] stateAndLevel = value.split(":", -1);
    if (stateAndLevel.length != 2) {
      throw new IllegalArgumentException("not a channel setting: " + value);
    }
    return new ChannelSetting(isOn(stateAndLevel[0]), volumeOf(stateAndLevel[1]));
  }

  private static boolean isOn(String state) {
    return switch (state) {
      case ON -> true;
      case OFF -> false;
      default -> throw new IllegalArgumentException("neither on nor off: " + state);
    };
  }

  private static Volume volumeOf(String percent) {
    return new Volume(Integer.parseInt(percent));
  }
}
