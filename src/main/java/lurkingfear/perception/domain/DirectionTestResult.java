package lurkingfear.perception.domain;

public record DirectionTestResult(
    double meanDeviation, double meanDeviationWithoutConfusions, int confusions) {}
