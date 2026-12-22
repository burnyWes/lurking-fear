package lurkingfear.perception.domain;

public interface SpatialSound {

  void repeatFrom(Angle directionFromStart);

  void face(Heading heading);

  void silence();
}
