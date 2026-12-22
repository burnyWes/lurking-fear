package lurkingfear.perception.application;

import lurkingfear.perception.domain.Angle;

final class SpokenDeviation {

  private SpokenDeviation() {}

  static String of(Angle deviation) {
    long degrees = Math.round(deviation.magnitude());
    if (degrees == 0) {
      return "Genau getroffen.";
    }
    String side = deviation.degrees() > 0 ? "rechts" : "links";
    return degrees + " Grad " + side + " daneben.";
  }

  static String degrees(double value) {
    return Math.round(value) + " Grad";
  }
}
