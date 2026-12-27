package lurkingfear.game.domain;

public enum Music {
  MENU,
  BRIEFING,
  RESULTS,
  TUTORIAL,
  ARCADE,
  GAME_OVER,
  CUTE;

  public boolean loops() {
    return this != GAME_OVER;
  }
}
