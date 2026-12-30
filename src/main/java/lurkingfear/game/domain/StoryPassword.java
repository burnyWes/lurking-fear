package lurkingfear.game.domain;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

public record StoryPassword(List<PasswordStroke> strokes) {

  public static final int LENGTH = 4;

  public StoryPassword {
    if (strokes == null || strokes.size() != LENGTH || strokes.stream().anyMatch(Objects::isNull)) {
      throw new IllegalArgumentException("a password consists of exactly " + LENGTH + " strokes");
    }
    strokes = List.copyOf(strokes);
  }

  public static StoryPassword of(PasswordStroke... strokes) {
    return new StoryPassword(Arrays.asList(strokes));
  }

  public String shown() {
    return strokes.stream().map(PasswordStroke::arrow).collect(Collectors.joining(" "));
  }
}
