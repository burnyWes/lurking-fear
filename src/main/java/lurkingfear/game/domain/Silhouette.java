package lurkingfear.game.domain;

import java.util.Optional;

public record Silhouette(LateralSpan body, Optional<LateralSpan> head) {

  public static Silhouette centered(double bodyWidthMeters, double headWidthMeters) {
    return new Silhouette(
        LateralSpan.centered(bodyWidthMeters), Optional.of(LateralSpan.centered(headWidthMeters)));
  }

  public boolean showsHeadAt(Angle aimError, Distance distance) {
    return head.filter(visibleHead -> visibleHead.covers(aimError, distance, 0)).isPresent();
  }

  public boolean showsBodyAt(Angle aimError, Distance distance, double spreadDegrees) {
    return body.covers(aimError, distance, spreadDegrees);
  }
}
