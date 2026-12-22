package lurkingfear.perception.application;

import java.util.List;
import java.util.function.UnaryOperator;
import lurkingfear.perception.domain.Angle;
import lurkingfear.perception.domain.Announcement;
import lurkingfear.perception.domain.DirectionGuess;
import lurkingfear.perception.domain.DirectionTestResult;
import lurkingfear.perception.domain.DirectionTestRun;
import lurkingfear.perception.domain.HeadingReference;
import lurkingfear.perception.domain.HeadingSource;
import lurkingfear.perception.domain.SpatialSound;
import lurkingfear.perception.domain.Speaker;

public final class DirectionTest implements Measurement {

  private static final String INSTRUCTIONS =
      "Richtungstest. Ein Geräusch kommt aus einer von acht Richtungen. Dreh dich hin und"
          + " wische nach unten.";

  private final Speaker speaker;
  private final SpatialSound sound;
  private final HeadingSource headingSource;
  private final UnaryOperator<List<Angle>> order;
  private DirectionTestRun run;
  private HeadingReference reference;

  public DirectionTest(
      Speaker speaker,
      SpatialSound sound,
      HeadingSource headingSource,
      UnaryOperator<List<Angle>> order) {
    this.speaker = speaker;
    this.sound = sound;
    this.headingSource = headingSource;
    this.order = order;
  }

  @Override
  public void begin() {
    reference = new HeadingReference(headingSource.currentFacing());
    run = new DirectionTestRun(order.apply(DirectionTestRun.EIGHT_DIRECTIONS));
    sound.repeatFrom(run.currentTarget());
    speaker.say(new Announcement(INSTRUCTIONS));
  }

  @Override
  public void onFrame() {
    sound.face(reference.headingOf(headingSource.currentFacing()));
  }

  @Override
  public void shoot() {
    if (run.isFinished()) {
      speaker.say(new Announcement(summary(run.result())));
      return;
    }
    DirectionGuess guess =
        run.record(reference.headingOf(headingSource.currentFacing()).direction());
    String feedback = SpokenDeviation.of(guess.deviation());
    if (guess.isFrontBackConfusion()) {
      feedback += " Vorne und hinten verwechselt.";
    }
    if (run.isFinished()) {
      sound.silence();
      speaker.say(new Announcement(feedback + " " + summary(run.result())));
    } else {
      sound.repeatFrom(run.currentTarget());
      speaker.say(new Announcement(feedback + " Nächstes Geräusch."));
    }
  }

  @Override
  public void stop() {
    sound.silence();
  }

  private static String summary(DirectionTestResult result) {
    String confusions =
        result.confusions() == 1 ? "1 Verwechslung" : result.confusions() + " Verwechslungen";
    return "Richtungstest beendet. Mittlere Abweichung "
        + SpokenDeviation.degrees(result.meanDeviation())
        + ", ohne Verwechslungen "
        + SpokenDeviation.degrees(result.meanDeviationWithoutConfusions())
        + ". "
        + confusions
        + " von vorne und hinten.";
  }
}
