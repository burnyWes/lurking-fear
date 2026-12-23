package lurkingfear.game.domain;

public record Highscore(RoundStatistics round, CalendarDate achievedOn) {

  public boolean isBeatenBy(RoundStatistics candidate) {
    if (candidate.zombiesKilled() != round.zombiesKilled()) {
      return candidate.zombiesKilled() > round.zombiesKilled();
    }
    return candidate.duration().isShorterThan(round.duration());
  }
}
