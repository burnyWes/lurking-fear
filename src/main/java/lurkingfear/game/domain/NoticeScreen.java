package lurkingfear.game.domain;

public record NoticeScreen(String heading, String notice) implements Screen {

  public NoticeScreen {
    ShownText.require(heading, "a notice heading");
    ShownText.require(notice, "a notice");
  }
}
