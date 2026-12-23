package lurkingfear.game.domain;

public enum Music {
  MENU,
  TUTORIAL,
  ARCADE,
  GAME_OVER;

  public boolean loops() {
    return this != GAME_OVER;
  }
}
