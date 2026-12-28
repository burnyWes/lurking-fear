package lurkingfear.game.domain;

import java.util.Objects;
import java.util.Optional;

public record MapScreen(String heading, Optional<Button> button, MapPicture picture)
    implements Screen {

  public MapScreen {
    ShownText.require(heading, "a map heading");
    Objects.requireNonNull(button);
    Objects.requireNonNull(picture);
  }
}
