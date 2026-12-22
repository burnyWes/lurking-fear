package lurkingfear.perception.application;

import java.util.Optional;
import lurkingfear.perception.domain.Angle;
import lurkingfear.perception.domain.Heading;
import lurkingfear.perception.domain.SpatialSound;

final class RecordingSpatialSound implements SpatialSound {

  private Angle source;
  private Heading heading;

  @Override
  public void repeatFrom(Angle directionFromStart) {
    source = directionFromStart;
  }

  @Override
  public void face(Heading heading) {
    this.heading = heading;
  }

  @Override
  public void silence() {
    source = null;
  }

  Optional<Angle> playingFrom() {
    return Optional.ofNullable(source);
  }

  Heading lastHeading() {
    return heading;
  }
}
