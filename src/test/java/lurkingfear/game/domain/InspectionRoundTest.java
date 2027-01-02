package lurkingfear.game.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.Test;

class InspectionRoundTest {

  private static final Moment START = new Moment(0);
  private static final Angle NORTH = new Angle(0);
  private static final Angle EAST = new Angle(90);
  private static final Angle SOUTH = new Angle(180);

  @Test
  void the_obstacle_ahead_is_inspected_plainly() {
    assertThat(nookRound().inspect(NORTH)).contains(new Inspection.Plain(Barrier.SMALL));
  }

  @Test
  void the_window_ahead_is_inspected() {
    assertThat(nookRound().inspect(EAST)).contains(new Inspection.Window(false));
  }

  @Test
  void nothing_is_inspected_facing_open_floor() {
    assertThat(nookRound().inspect(SOUTH)).isEmpty();
  }

  @Test
  void a_round_without_walking_inspects_nothing() {
    assertThat(Round.arcade(START, new FixedRandomness(0)).inspect(NORTH)).isEmpty();
  }

  private static Round nookRound() {
    Arena nook =
        Arena.drawn(List.of("0s", "0P", "E0"))
            .withFixtures(List.of(Fixture.window(new Tile(1, 1), WallFace.Side.EAST)));
    return Round.under(
        RoundRules.story(nook, List.of(), List.of(ChainLink.EXIT)), START, new FixedRandomness(0));
  }
}
