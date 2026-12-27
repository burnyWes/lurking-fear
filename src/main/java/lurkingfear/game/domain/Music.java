package lurkingfear.game.domain;

public enum Music {
  MENU,
  BRIEFING,
  TUTORIAL,
  ARCADE,
  GAME_OVER,
  CUTE;

  public boolean loops() {
    return this != GAME_OVER;
  }
}
