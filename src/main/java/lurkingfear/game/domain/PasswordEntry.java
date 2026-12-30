package lurkingfear.game.domain;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public final class PasswordEntry {

  private static final String MISSING = "_";

  private final List<PasswordStroke> entered = new ArrayList<>();

  public Optional<StoryPassword> add(PasswordStroke stroke) {
    entered.add(stroke);
    if (entered.size() < StoryPassword.LENGTH) {
      return Optional.empty();
    }
    StoryPassword password = new StoryPassword(entered);
    clear();
    return Optional.of(password);
  }

  public List<PasswordStroke> entered() {
    return List.copyOf(entered);
  }

  public void clear() {
    entered.clear();
  }

  public String shown() {
    return Stream.concat(
            entered.stream().map(PasswordStroke::arrow),
            Stream.generate(() -> MISSING).limit(StoryPassword.LENGTH - entered.size()))
        .collect(Collectors.joining(" "));
  }
}
