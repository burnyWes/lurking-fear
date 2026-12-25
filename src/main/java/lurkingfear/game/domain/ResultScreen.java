package lurkingfear.game.domain;

public record ResultScreen(String heading) implements Screen {

  public ResultScreen {
    ShownText.require(heading, "a result heading");
  }
}
