package lurkingfear.game.domain;

import java.util.Objects;

public record RoundScreen(PlayerStatus status) implements Screen {

  public RoundScreen {
    Objects.requireNonNull(status);
  }
}
