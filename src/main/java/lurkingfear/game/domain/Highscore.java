package lurkingfear.game.domain;

public record Highscore(RoundStatistics round, CalendarDate achievedOn) {

  public boolean isBeatenBy(RoundStatistics candidate) {
    int candidateKills = candidate.kills().total();
    int recordKills = round.kills().total();
    if (candidateKills != recordKills) {
      return candidateKills > recordKills;
    }
    return candidate.duration().isShorterThan(round.duration());
  }
}
