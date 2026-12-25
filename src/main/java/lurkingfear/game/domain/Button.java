package lurkingfear.game.domain;

import java.util.Optional;

public record Button(String label, Optional<String> value) {

  public Button {
    ShownText.require(label, "a button label");
    value.ifPresent(text -> ShownText.require(text, "a button value"));
  }

  public static Button labeled(String label) {
    return new Button(label, Optional.empty());
  }
}
