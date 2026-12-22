package lurkingfear.perception.application;

import lurkingfear.perception.domain.AimRun;
import lurkingfear.perception.domain.AimSpread;
import lurkingfear.perception.domain.Angle;
import lurkingfear.perception.domain.Announcement;
import lurkingfear.perception.domain.HeadingReference;
import lurkingfear.perception.domain.HeadingSource;
import lurkingfear.perception.domain.SpatialSound;
import lurkingfear.perception.domain.Speaker;

public final class AimTest implements Measurement {

  public static final Angle TARGET = new Angle(90);
  private static final int SHOTS = 10;
  private static final String INSTRUCTIONS =
      "Zielgenauigkeit. Das Geräusch bleibt rechts von dir an einem festen Ort. Ziele zehnmal"
          + " und wische jeweils nach unten. Dreh dich nach jedem Schuss etwas weg.";

  private final Speaker speaker;
  private final SpatialSound sound;
  private final HeadingSource headingSource;
  private AimRun run;
  private HeadingReference reference;

  public AimTest(Speaker speaker, SpatialSound sound, HeadingSource headingSource) {
    this.speaker = speaker;
    this.sound = sound;
    this.headingSource = headingSource;
  }

  @Override
  public void begin() {
    reference = new HeadingReference(headingSource.currentFacing());
    run = new AimRun(TARGET, SHOTS);
    sound.repeatFrom(run.target());
    speaker.say(new Announcement(INSTRUCTIONS));
  }

  @Override
  public void onFrame() {
    sound.face(reference.headingOf(headingSource.currentFacing()));
  }

  @Override
  public void shoot() {
    if (run.isFinished()) {
      speaker.say(new Announcement(summary(run.spread())));
      return;
    }
    String feedback =
        SpokenDeviation.of(
            run.shoot(reference.headingOf(headingSource.currentFacing()).direction()));
    if (run.isFinished()) {
      sound.silence();
      speaker.say(new Announcement(feedback + " " + summary(run.spread())));
    } else {
      speaker.say(new Announcement(feedback + " Noch " + run.remainingShots() + "."));
    }
  }

  @Override
  public void stop() {
    sound.silence();
  }

  private static String summary(AimSpread spread) {
    return "Zielgenauigkeit beendet. Mittlere Abweichung "
        + SpokenDeviation.degrees(spread.meanAbsoluteDeviation())
        + ", Streuung "
        + SpokenDeviation.degrees(spread.standardDeviation())
        + ". Die Hälfte der Schüsse lag innerhalb von "
        + SpokenDeviation.degrees(spread.medianAbsoluteDeviation())
        + ".";
  }
}
