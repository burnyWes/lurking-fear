package lurkingfear.game.application;

import java.util.List;
import java.util.Optional;
import lurkingfear.game.domain.Announcement;
import lurkingfear.game.domain.Clock;
import lurkingfear.game.domain.Gesture;
import lurkingfear.game.domain.GestureRecognizer;
import lurkingfear.game.domain.GestureThresholds;
import lurkingfear.game.domain.Heading;
import lurkingfear.game.domain.HeadingReference;
import lurkingfear.game.domain.HeadingSource;
import lurkingfear.game.domain.Randomness;
import lurkingfear.game.domain.ScreenSize;
import lurkingfear.game.domain.SoundCue;
import lurkingfear.game.domain.SoundStage;
import lurkingfear.game.domain.Speaker;
import lurkingfear.game.domain.TouchTrace;
import lurkingfear.game.domain.TutorialRound;

public final class PlayTutorial {

  private static final Announcement HOW_TO_START =
      new Announcement(
          "VoiceOver jetzt mit Dreifachklick ausschalten. Halte das iPhone vor dich und tippe,"
              + " um das Tutorial zu starten.");
  private static final Announcement ROUND_STARTED =
      new Announcement(
          "Vor dir steht ein Zombie. Nach unten wischen schießt, nach rechts wischen lädt nach.");

  private final Speaker speaker;
  private final SoundStage stage;
  private final HeadingSource headingSource;
  private final Clock clock;
  private final Randomness randomness;
  private final GestureRecognizer recognizer = new GestureRecognizer(GestureThresholds.standard());
  private Optional<TutorialRound> round = Optional.empty();
  private HeadingReference front;

  public PlayTutorial(
      Speaker speaker,
      SoundStage stage,
      HeadingSource headingSource,
      Clock clock,
      Randomness randomness) {
    this.speaker = speaker;
    this.stage = stage;
    this.headingSource = headingSource;
    this.clock = clock;
    this.randomness = randomness;
  }

  public void begin() {
    speaker.say(HOW_TO_START);
  }

  public void onFrame() {
    runningRound()
        .ifPresent(running -> {
          stage.face(currentHeading());
          play(running.advance(clock.now()));
          announceStatisticsIfOver(running);
        });
  }

  public void onTouch(TouchTrace trace, ScreenSize screen) {
    recognizer.recognize(trace, screen).ifPresent(this::respondTo);
  }

  private void respondTo(Gesture gesture) {
    Optional<TutorialRound> running = runningRound();
    if (running.isEmpty()) {
      if (gesture.isTap()) {
        startRound();
      }
      return;
    }
    switch (gesture) {
      case SWIPE_DOWN -> play(running.get().shoot(currentHeading().direction(), clock.now()));
      case SWIPE_RIGHT -> play(running.get().reload(clock.now()));
      case SWIPE_LEFT, TAP_TOP, TAP_BOTTOM -> {}
    }
  }

  private void startRound() {
    front = new HeadingReference(headingSource.currentFacing());
    TutorialRound started = TutorialRound.begin(clock.now(), randomness);
    round = Optional.of(started);
    stage.placeListener(started.playerPosition());
    stage.face(currentHeading());
    speaker.say(ROUND_STARTED);
    play(started.advance(clock.now()));
  }

  private void announceStatisticsIfOver(TutorialRound running) {
    if (running.isOver()) {
      speaker.say(new Announcement(SpokenStatistics.of(running.statistics())));
    }
  }

  private Optional<TutorialRound> runningRound() {
    return round.filter(started -> !started.isOver());
  }

  private Heading currentHeading() {
    return front.headingOf(headingSource.currentFacing());
  }

  private void play(List<SoundCue> cues) {
    cues.forEach(stage::play);
  }
}
