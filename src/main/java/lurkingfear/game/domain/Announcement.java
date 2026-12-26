package lurkingfear.game.domain;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Stream;

public record Announcement(List<String> phrases) {

  public Announcement {
    if (phrases == null || phrases.isEmpty()) {
      throw new IllegalArgumentException("an announcement needs at least one phrase");
    }
    if (phrases.stream().anyMatch(phrase -> phrase == null || phrase.isBlank())) {
      throw new IllegalArgumentException("an announcement needs text in every phrase");
    }
    phrases = phrases.stream().map(String::strip).toList();
  }

  public Announcement(String text) {
    this(Collections.singletonList(text));
  }

  public static Announcement of(String... phrases) {
    return new Announcement(Arrays.asList(phrases));
  }

  public Announcement then(Announcement next) {
    return new Announcement(Stream.concat(phrases.stream(), next.phrases.stream()).toList());
  }

  public Announcement then(String phrase) {
    return then(new Announcement(phrase));
  }

  public String text() {
    return String.join(" ", phrases);
  }
}
