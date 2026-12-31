package lurkingfear.game.domain;

import java.util.List;
import java.util.Optional;

public record WindowGlow(double leftShare, double rightShare, double floorOpacity) {

  private static final double BRIGHTEST_FLOOR = 0.15;
  private static final double FLOOR_DARK_FROM_METERS = 3;

  public static Optional<WindowGlow> of(Fixture window, Position listener, Heading heading) {
    List<ScreenBearing> edges =
        window.windowEdges().stream()
            .map(edge -> ScreenBearing.of(listener, edge, heading))
            .toList();
    if (edges.stream().allMatch(edge -> edge.visibility() <= 0)) {
      return Optional.empty();
    }
    double firstDegrees = edges.getFirst().offset().degrees();
    double secondDegrees =
        firstDegrees + edges.getLast().offset().minus(edges.getFirst().offset()).degrees();
    double apart = listener.distanceTo(window.spot()).meters();
    return Optional.of(
        new WindowGlow(
            ScreenBearing.shareAt(Math.min(firstDegrees, secondDegrees)),
            ScreenBearing.shareAt(Math.max(firstDegrees, secondDegrees)),
            BRIGHTEST_FLOOR * Math.max(0, 1 - apart / FLOOR_DARK_FROM_METERS)));
  }
}
