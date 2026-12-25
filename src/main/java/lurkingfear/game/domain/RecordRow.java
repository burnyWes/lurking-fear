package lurkingfear.game.domain;

public record RecordRow(String label, String value) {

  public RecordRow {
    ShownText.require(label, "a record label");
    ShownText.require(value, "a record value");
  }
}
