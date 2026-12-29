package lurkingfear.game.application;

import java.util.Optional;
import lurkingfear.game.domain.Clock;
import lurkingfear.game.domain.MenuEdges;
import lurkingfear.game.domain.Milliseconds;
import lurkingfear.game.domain.Moment;
import lurkingfear.game.domain.Sound;
import lurkingfear.game.domain.SoundCue;
import lurkingfear.game.domain.SoundStage;
import lurkingfear.game.domain.Speaker;
import lurkingfear.game.domain.Turn;

final class EdgeHint {

  static final Milliseconds FIRST_AFTER_SILENCE = new Milliseconds(300);
  static final Milliseconds RIGHT_AFTER_LEFT = new Milliseconds(250);
  static final Milliseconds REPEAT_EVERY = new Milliseconds(4000);

  private final Speaker speaker;
  private final SoundStage stage;
  private final Clock clock;
  private MenuEdges hinted = MenuEdges.NONE;
  private Optional<Moment> nextRound = Optional.empty();
  private Optional<Moment> nextRight = Optional.empty();

  EdgeHint(Speaker speaker, SoundStage stage, Clock clock) {
    this.speaker = speaker;
    this.stage = stage;
    this.clock = clock;
  }

  void pace(MenuEdges edges) {
    boolean speaking = speaker.isSpeaking();
    if (speaking || !edges.equals(hinted)) {
      hinted = edges;
      startOver();
    }
    if (speaking || !hinted.any()) {
      return;
    }
    Moment now = clock.now();
    Moment due = nextRound.orElseGet(() -> now.plus(FIRST_AFTER_SILENCE));
    nextRound = Optional.of(due);
    if (now.hasReached(due)) {
      beginRoundAt(due);
    }
    nextRight
        .filter(now::hasReached)
        .ifPresent(reached -> {
          nextRight = Optional.empty();
          stage.play(SoundCue.hardTo(Sound.MENU_EDGE_RIGHT, Turn.RIGHT));
        });
  }

  private void beginRoundAt(Moment start) {
    nextRound = Optional.of(start.plus(REPEAT_EVERY));
    if (!hinted.moreToTheLeft()) {
      nextRight = Optional.of(start);
      return;
    }
    stage.play(SoundCue.hardTo(Sound.MENU_EDGE_LEFT, Turn.LEFT));
    nextRight =
        hinted.moreToTheRight() ? Optional.of(start.plus(RIGHT_AFTER_LEFT)) : Optional.empty();
  }

  private void startOver() {
    nextRound = Optional.empty();
    nextRight = Optional.empty();
  }
}
