package lurkingfear.game.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class SafeRoundTest {

  private static final Moment START = new Moment(0);
  private static final Angle NORTH = new Angle(0);
  private static final Angle EAST = new Angle(90);
  private static final Angle SOUTH = new Angle(180);
  private static final Position SAFE_CENTER = new Position(0.5, 2.5);
  private static final Position EXIT_CENTER = new Position(4.5, 2.5);
  private static final Angle ONE_NUMBER = new Angle(6);

  private final FixedRandomness randomness = new FixedRandomness(0);
  private final Round round = Round.story(StoryLevel.SAFE_TEST, START, randomness);

  @Test
  void the_safe_test_has_no_enemies() {
    assertThat(round.emitterPositions()).isEmpty();
  }

  @Test
  void the_safe_pings_at_the_start_and_every_three_seconds_while_the_exit_stays_silent() {
    assertThat(round.advance(START, NORTH)).contains(SoundCue.at(Sound.EXIT_PING, SAFE_CENTER));
    assertThat(round.advance(new Moment(2999), NORTH)).isEmpty();
    assertThat(round.advance(new Moment(3000), NORTH))
        .containsExactly(SoundCue.at(Sound.EXIT_PING, SAFE_CENTER));
  }

  @Test
  void stepping_onto_the_safe_reports_it_exactly_once() {
    walkOntoTheSafe();

    assertThat(round.safeReached()).isEmpty();
    round.advance(new Moment(2100), NORTH);
    assertThat(round.safeReached()).isEmpty();
  }

  @Test
  void stepping_off_and_back_onto_the_safe_reports_it_again() {
    walkOntoTheSafe();
    round.safeReached();

    round.startWalking(new Moment(2000), WalkDirection.FORWARD);
    advanceInSteps(new Moment(2000), new Moment(2600), SOUTH);
    round.stopWalking();
    round.advance(new Moment(2700), SOUTH);
    assertThat(round.safeReached()).isEmpty();
    round.startWalking(new Moment(2700), WalkDirection.FORWARD);
    advanceInSteps(new Moment(2700), new Moment(3500), NORTH);

    assertThat(round.safeReached()).isPresent();
  }

  @Test
  void the_closed_safe_keeps_the_exit_shut() {
    walkOntoTheSafe();
    round.startWalking(new Moment(2000), WalkDirection.FORWARD);

    advanceInSteps(new Moment(2000), new Moment(6500), EAST);

    assertThat(round.isOver()).isFalse();
  }

  @Test
  void the_open_safe_lets_the_exit_ping_at_once_and_entering_it_ends_the_round() {
    Safe safe = walkOntoTheSafe();
    open(safe);

    round.openSafe(new Moment(2000));

    assertThat(round.advance(new Moment(2000), NORTH))
        .contains(SoundCue.at(Sound.EXIT_PING, EXIT_CENTER));
    round.startWalking(new Moment(2000), WalkDirection.FORWARD);
    advanceInSteps(new Moment(2000), new Moment(6500), EAST);
    assertThat(round.ending()).contains(RoundEnding.EXIT_REACHED);
  }

  @Test
  void an_unopened_safe_cannot_clear_the_way() {
    walkOntoTheSafe();

    assertThatThrownBy(() -> round.openSafe(new Moment(2000)))
        .isInstanceOf(IllegalStateException.class);
  }

  @Test
  void leaving_the_safe_keeps_its_combination() {
    Safe safe = walkOntoTheSafe();
    safe.turn(ONE_NUMBER, new Moment(2000));

    round.leaveSafe();

    assertThat(safe.mark()).isEqualTo(new Angle(0));
    open(safe);
    assertThat(safe.isOpen()).isTrue();
  }

  @Test
  void levels_without_a_safe_never_report_one() {
    Round levelOne = Round.story(StoryLevel.ONE, START, new FixedRandomness(0));

    levelOne.advance(START, NORTH);

    assertThat(levelOne.safeReached()).isEmpty();
  }

  private Safe walkOntoTheSafe() {
    round.startWalking(START, WalkDirection.FORWARD);
    advanceInSteps(START, new Moment(2000), NORTH);
    round.stopWalking();
    return round.safeReached().orElseThrow();
  }

  private void open(Safe safe) {
    SafeTest.enter(safe, Combination.rolled(new FixedRandomness(0)), new Moment(2000));
  }

  private List<SoundCue> advanceInSteps(Moment from, Moment to, Angle aim) {
    List<SoundCue> cues = new ArrayList<>();
    for (long time = from.millis(); time <= to.millis(); time += 100) {
      cues.addAll(round.advance(new Moment(time), aim));
    }
    return cues;
  }

  @Test
  void the_closed_safe_is_the_shown_goal_and_the_exit_is_not() {
    assertThat(round.pingingGoalTiles()).containsExactly(new Tile(0, 2));

    Safe safe = walkOntoTheSafe();
    open(safe);
    round.openSafe(new Moment(2000));

    assertThat(round.pingingGoalTiles()).isEmpty();
  }
}
