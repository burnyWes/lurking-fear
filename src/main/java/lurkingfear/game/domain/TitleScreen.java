package lurkingfear.game.domain;

import java.util.Objects;
import java.util.Optional;

public record TitleScreen(Optional<Button> button) implements Screen {

  public TitleScreen {
    Objects.requireNonNull(button);
  }
}
