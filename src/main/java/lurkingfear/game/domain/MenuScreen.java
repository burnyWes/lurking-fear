package lurkingfear.game.domain;

import java.util.Objects;
import java.util.Optional;

public record MenuScreen(String heading, Optional<Button> button) implements Screen {

  public MenuScreen {
    ShownText.require(heading, "a menu heading");
    Objects.requireNonNull(button);
  }
}
