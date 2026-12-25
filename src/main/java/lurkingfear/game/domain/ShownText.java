package lurkingfear.game.domain;

final class ShownText {

  private ShownText() {}

  static void require(String text, String what) {
    if (text == null || text.isBlank()) {
      throw new IllegalArgumentException(what + " needs text");
    }
  }
}
