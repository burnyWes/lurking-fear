package lurkingfear.game.application;

import java.util.Optional;
import lurkingfear.game.domain.Announcement;
import lurkingfear.game.domain.MedikitUse;
import lurkingfear.game.domain.Mood;

final class SpokenMedikit {

  private SpokenMedikit() {}

  static Optional<Announcement> of(MedikitUse use, Mood mood) {
    return switch (use) {
      case HEALED -> Optional.empty();
      case UNHURT -> Optional.of(new Announcement(unhurt(mood)));
      case NONE_CARRIED -> Optional.of(new Announcement("Ich habe kein Medikit."));
    };
  }

  static String howToUse(ControlScheme controls) {
    return controls.either(
        "Mit einem Wisch mit zwei Fingern nach oben benutze ich es.",
        "Mit der Taste M benutze ich es.");
  }

  private static String unhurt(Mood mood) {
    return switch (mood) {
      case SCARY -> "Ich bin unverletzt.";
      case CUTE -> "Mir geht es prima.";
    };
  }
}
