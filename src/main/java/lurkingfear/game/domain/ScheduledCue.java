package lurkingfear.game.domain;

public record ScheduledCue(SoundCue cue, Moment due) {

  public boolean isDueBy(Moment now) {
    return now.hasReached(due);
  }
}
