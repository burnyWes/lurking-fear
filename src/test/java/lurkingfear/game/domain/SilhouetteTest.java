package lurkingfear.game.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Optional;
import org.junit.jupiter.api.Test;

class SilhouetteTest {

  private static final Distance TWO_METERS = new Distance(2);

  @Test
  void a_centered_silhouette_has_body_and_head_in_the_middle() {
    assertThat(Silhouette.centered(0.6, 0.14))
        .isEqualTo(
            new Silhouette(new LateralSpan(-0.3, 0.3), Optional.of(new LateralSpan(-0.07, 0.07))));
  }

  @Test
  void shows_its_head_only_where_the_head_is() {
    Silhouette zombie = Silhouette.centered(0.6, 0.14);

    assertThat(zombie.showsHeadAt(new Angle(1.9), TWO_METERS)).isTrue();
    assertThat(zombie.showsHeadAt(new Angle(2.1), TWO_METERS)).isFalse();
  }

  @Test
  void a_hidden_head_never_shows() {
    Silhouette fromBehind = new Silhouette(LateralSpan.centered(0.4), Optional.empty());

    assertThat(fromBehind.showsHeadAt(new Angle(0), TWO_METERS)).isFalse();
    assertThat(fromBehind.showsBodyAt(new Angle(0), TWO_METERS, 0)).isTrue();
  }
}
