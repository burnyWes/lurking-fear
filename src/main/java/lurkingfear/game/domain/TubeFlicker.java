package lurkingfear.game.domain;

import java.util.List;
import java.util.Optional;

public record TubeFlicker(
    double centerShare, double widthShare, double opacity, List<Milliseconds> peaks) {

  private static final double BRIGHTEST = 0.5;
  private static final double NARROWEST = 0.2;
  private static final double WIDEST = 0.6;

  public TubeFlicker {
    peaks = List.copyOf(peaks);
  }

  public static Optional<TubeFlicker> of(SoundCue cue, Position listener, Heading heading) {
    List<Milliseconds> peaks = cue.sound().flickerPeaks();
    if (peaks.isEmpty() || cue.muffled() || cue.source().isEmpty()) {
      return Optional.empty();
    }
    ScreenBearing bearing = ScreenBearing.of(listener, cue.source().get(), heading);
    double loudness = cue.loudness().fraction();
    double opacity = BRIGHTEST * loudness * bearing.visibility();
    if (opacity <= 0) {
      return Optional.empty();
    }
    return Optional.of(
        new TubeFlicker(
            bearing.share(), NARROWEST + (WIDEST - NARROWEST) * loudness, opacity, peaks));
  }
}
