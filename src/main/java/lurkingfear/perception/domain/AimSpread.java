package lurkingfear.perception.domain;

import java.util.List;

public record AimSpread(List<Angle> deviations) {

  public AimSpread {
    if (deviations.isEmpty()) {
      throw new IllegalArgumentException("a spread needs at least one shot");
    }
    deviations = List.copyOf(deviations);
  }

  public double meanAbsoluteDeviation() {
    return deviations.stream().mapToDouble(Angle::magnitude).average().orElseThrow();
  }

  public double standardDeviation() {
    double mean = deviations.stream().mapToDouble(Angle::degrees).average().orElseThrow();
    double variance =
        deviations.stream()
            .mapToDouble(deviation -> Math.pow(deviation.degrees() - mean, 2))
            .average()
            .orElseThrow();
    return Math.sqrt(variance);
  }

  public double medianAbsoluteDeviation() {
    double[] sorted = deviations.stream().mapToDouble(Angle::magnitude).sorted().toArray();
    int middle = sorted.length / 2;
    return sorted.length % 2 == 1 ? sorted[middle] : (sorted[middle - 1] + sorted[middle]) / 2;
  }
}
