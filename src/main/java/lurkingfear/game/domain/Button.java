package lurkingfear.game.domain;

import java.util.Objects;
import java.util.Optional;

public record Button(String label, Optional<String> value, MenuEdges edges) {

  public Button {
    ShownText.require(label, "a button label");
    value.ifPresent(text -> ShownText.require(text, "a button value"));
    Objects.requireNonNull(edges);
  }

  public Button(String label, Optional<String> value) {
    this(label, value, MenuEdges.NONE);
  }

  public static Button labeled(String label) {
    return new Button(label, Optional.empty());
  }

  public Button withEdges(MenuEdges neighbours) {
    return new Button(label, value, neighbours);
  }
}
