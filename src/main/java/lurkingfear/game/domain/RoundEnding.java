package lurkingfear.game.domain;

public enum RoundEnding {
  CLEARED(new Milliseconds(0)),
  PLAYER_KILLED(new Milliseconds(3000)),
  EXIT_REACHED(new Milliseconds(0));

  private final Milliseconds statisticsPause;

  RoundEnding(Milliseconds statisticsPause) {
    this.statisticsPause = statisticsPause;
  }

  public Milliseconds statisticsPause() {
    return statisticsPause;
  }
}
