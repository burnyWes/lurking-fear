package lurkingfear.perception.domain;

public record DeviceOrientation(double alpha, double beta, double gamma) {

  public Angle facing() {
    double cosAlpha = Math.cos(Math.toRadians(alpha));
    double sinAlpha = Math.sin(Math.toRadians(alpha));
    double cosBeta = Math.cos(Math.toRadians(beta));
    double sinBeta = Math.sin(Math.toRadians(beta));
    double cosGamma = Math.cos(Math.toRadians(gamma));
    double sinGamma = Math.sin(Math.toRadians(gamma));

    double topEast = -cosBeta * sinAlpha;
    double topNorth = cosAlpha * cosBeta;
    double backEast = -(cosGamma * sinAlpha * sinBeta + cosAlpha * sinGamma);
    double backNorth = -(sinAlpha * sinGamma - cosAlpha * cosGamma * sinBeta);

    return new Angle(Math.toDegrees(Math.atan2(topEast + backEast, topNorth + backNorth)));
  }
}
