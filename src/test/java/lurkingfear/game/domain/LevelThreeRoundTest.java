package lurkingfear.game.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class LevelThreeRoundTest {

  private static final Moment START = new Moment(0);
  private static final Angle SOUTH = new Angle(180);
  private static final Milliseconds FRAME = new Milliseconds(100);
  private static final Moment ONE_TILE_SOUTH = new Moment(600);
  private static final Position MAIN_ENTRANCE = new Position(13, 10.5);

  private final Round round = Round.story(StoryLevel.THREE, START, new FixedRandomness(0));

  @Test
  void nothing_pings_at_the_start() {
    List<SoundCue> heard = new ArrayList<>(round.advance(START, SOUTH));
    heard.addAll(advanceInSteps(round, START.plus(FRAME), new Moment(9000), SOUTH));

    assertThat(pings(heard)).isEmpty();
    assertThat(round.fieldToSpeak()).isEmpty();
  }

  @Test
  void the_first_step_south_speaks_the_first_field() {
    walk(round, SOUTH, START, ONE_TILE_SOUTH);

    assertThat(round.fieldToSpeak()).contains(FieldNumber.of(1));
  }

  @Test
  void once_the_first_field_is_spoken_the_main_entrance_pings_muffled() {
    walk(round, SOUTH, START, ONE_TILE_SOUTH);
    round.fieldToSpeak();
    Moment spoken = new Moment(5000);

    round.fieldSpoken(spoken);

    assertThat(pings(round.advance(spoken, SOUTH)))
        .containsExactly(SoundCue.at(Sound.EXIT_PING, MAIN_ENTRANCE).behindWall());
    assertThat(round.pingingGoalTiles())
        .containsExactlyInAnyOrder(new Tile(12, 10), new Tile(13, 10));
  }

  @Test
  void the_hall_row_arms_after_the_safe_and_lets_the_dog_break_in_at_the_south_window() {
    Optional<TriggerField> trigger = RoundRules.story(StoryLevel.THREE).trigger();

    assertThat(trigger)
        .hasValueSatisfying(field -> {
          assertThat(field.armedAfter()).contains(ChainLink.SAFE);
          assertThat(field.tiles()).hasSize(10).allMatch(tile -> tile.row() == 4);
          assertThat(field.entrance()).isEqualTo(new Position(13.5, 0.5));
          assertThat(field.window())
              .isEqualTo(Fixture.window(new Tile(13, 0), WallFace.Side.SOUTH));
        });
  }

  private static List<SoundCue> walk(Round round, Angle aim, Moment from, Moment until) {
    round.startWalking(from, WalkDirection.FORWARD);
    List<SoundCue> heard = advanceInSteps(round, from.plus(FRAME), until, aim);
    round.stopWalking();
    return heard;
  }

  private static List<SoundCue> advanceInSteps(Round round, Moment from, Moment until, Angle aim) {
    List<SoundCue> heard = new ArrayList<>();
    for (Moment now = from; until.hasReached(now); now = now.plus(FRAME)) {
      heard.addAll(round.advance(now, aim));
    }
    return heard;
  }

  private static List<SoundCue> pings(List<SoundCue> heard) {
    return heard.stream().filter(cue -> cue.sound() == Sound.EXIT_PING).toList();
  }
}
