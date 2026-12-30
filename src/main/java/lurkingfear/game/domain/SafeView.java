package lurkingfear.game.domain;

import java.util.Objects;

public record SafeView(String heading, Angle mark, int locked) implements Screen {

  public SafeView {
    ShownText.require(heading, "a safe heading");
    Objects.requireNonNull(mark);
    if (locked < 0 || locked > Combination.LENGTH) {
      throw new IllegalArgumentException(
          "a safe shows between 0 and " + Combination.LENGTH + " set numbers");
    }
  }
}
