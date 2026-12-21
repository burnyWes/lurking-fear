package lurkingfear.perception.domain;

public record Announcement(String text) {

  public Announcement {
    if (text == null || text.isBlank()) {
      throw new IllegalArgumentException("an announcement needs text");
    }
  }
}
