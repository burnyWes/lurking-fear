package lurkingfear.game.domain;

import java.util.List;

final class BareLevelOne {

  static final Arena ARENA =
      Arena.drawn(
              List.of(
                  "     00P0",
                  "     0000",
                  "     0000",
                  "     0000",
                  "     0000",
                  "        1",
                  "        0",
                  "        0",
                  "E       0",
                  "Z00000000"))
          .withFixtures(Arena.storyLevelOne().fixtures());

  private BareLevelOne() {}

  static RoundRules rules() {
    return RoundRules.story(ARENA, StoryLevel.ONE.fields(), StoryLevel.ONE.goalChain());
  }

  static Round round(Moment start, Randomness randomness) {
    return Round.under(rules(), start, randomness);
  }
}
