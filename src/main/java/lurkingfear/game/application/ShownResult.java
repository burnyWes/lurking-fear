package lurkingfear.game.application;

import lurkingfear.game.domain.RoundEnding;

final class ShownResult {

  private ShownResult() {}

  static String headingOf(RoundEnding ending) {
    return switch (ending) {
      case PLAYER_KILLED -> "Game over";
      case CLEARED -> "Tutorial geschafft";
      case EXIT_REACHED -> "Level geschafft";
    };
  }

  static String headingOf(RoundEnding ending, PlayedLevel level) {
    if (ending == RoundEnding.EXIT_REACHED && level instanceof PlayedLevel.Random) {
      return "Fahrstuhl erreicht";
    }
    return headingOf(ending);
  }
}
