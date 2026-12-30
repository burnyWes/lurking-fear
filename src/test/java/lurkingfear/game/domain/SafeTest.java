package lurkingfear.game.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class SafeTest {

  private static final Angle ONE_NUMBER_CLOCKWISE = new Angle(6);
  private static final Angle ONE_NUMBER_ANTICLOCKWISE = new Angle(-6);
  private static final Moment NOW = new Moment(10_000);
  private static final Moment ALMOST_A_SECOND_LATER = new Moment(10_999);
  private static final Moment A_SECOND_LATER = new Moment(11_000);

  private final Safe safe = new Safe(Combination.of(5, 1, 8));

  @Test
  void six_degrees_tick_once_and_eighteen_degrees_three_times() {
    assertThat(sounds(safe.turn(ONE_NUMBER_CLOCKWISE, NOW))).containsExactly(Sound.SAFE_TICK);
    assertThat(sounds(safe.turn(new Angle(18), NOW)))
        .containsExactly(Sound.SAFE_TICK, Sound.SAFE_TICK, Sound.SAFE_TICK);
  }

  @Test
  void leftover_degrees_add_up_to_the_next_number() {
    assertThat(safe.turn(new Angle(4), NOW)).isEmpty();
    assertThat(sounds(safe.turn(new Angle(2), NOW))).containsExactly(Sound.SAFE_TICK);
    assertThat(safe.mark()).isEqualTo(new Angle(9));
  }

  @Test
  void the_wanted_number_clunks_instead_of_ticking_when_reached_or_passed() {
    assertThat(sounds(safe.turn(new Angle(42), NOW)))
        .containsExactly(
            Sound.SAFE_TICK,
            Sound.SAFE_TICK,
            Sound.SAFE_TICK,
            Sound.SAFE_TICK,
            Sound.SAFE_CLUNK,
            Sound.SAFE_TICK,
            Sound.SAFE_TICK);
  }

  @Test
  void the_wanted_number_clunks_from_the_other_direction_as_well() {
    Safe turnedTheOtherWay = new Safe(Combination.of(37, 30, 20));

    assertThat(sounds(turnedTheOtherWay.turn(new Angle(-18), NOW)))
        .containsExactly(Sound.SAFE_TICK, Sound.SAFE_TICK, Sound.SAFE_CLUNK);
  }

  @Test
  void the_first_move_only_sets_the_direction() {
    assertThat(sounds(safe.turn(ONE_NUMBER_ANTICLOCKWISE, NOW))).containsExactly(Sound.SAFE_TICK);
    assertThat(safe.locked()).isZero();
  }

  @Test
  void turning_the_other_way_at_once_sets_the_number_where_the_turn_began() {
    turnBy(5);

    assertThat(sounds(safe.turn(ONE_NUMBER_ANTICLOCKWISE, NOW))).containsExactly(Sound.SAFE_LOCK);
    assertThat(safe.locked()).isEqualTo(1);
    assertThat(safe.dial()).isEqualTo(new DialNumber(4));
  }

  @Test
  void going_on_in_the_new_direction_sets_nothing_more() {
    turnBy(5);

    turnBy(-6);

    assertThat(safe.locked()).isEqualTo(1);
  }

  @Test
  void each_turn_of_direction_sets_the_next_number() {
    turnBy(5);
    turnBy(-4);

    assertThat(sounds(safe.turn(ONE_NUMBER_CLOCKWISE, NOW))).containsExactly(Sound.SAFE_LOCK);
    assertThat(safe.locked()).isEqualTo(2);
  }

  @Test
  void resting_a_second_on_the_third_number_opens_the_safe_when_the_first_two_were_right() {
    enterTheFirstTwo(5, 1);
    turnTo(8);

    assertThat(safe.rest(ALMOST_A_SECOND_LATER)).isEmpty();
    assertThat(sounds(safe.rest(A_SECOND_LATER))).containsExactly(Sound.SAFE_OPEN);
    assertThat(safe.isOpen()).isTrue();
    assertThat(safe.locked()).isEqualTo(3);
  }

  @Test
  void resting_on_the_third_number_after_a_wrong_first_two_rattles_and_resets_the_dial() {
    enterTheFirstTwo(6, 1);
    turnTo(8);

    assertThat(sounds(safe.rest(A_SECOND_LATER))).containsExactly(Sound.SAFE_RATTLE);
    assertThat(safe.isOpen()).isFalse();
    assertThat(safe.locked()).isZero();
    assertThat(safe.mark()).isEqualTo(new Angle(0));
  }

  @Test
  void resting_elsewhere_or_with_fewer_numbers_set_does_nothing() {
    turnTo(5);
    assertThat(safe.rest(A_SECOND_LATER)).isEmpty();

    enterTheFirstTwo(5, 1);
    turnTo(7);
    assertThat(safe.rest(A_SECOND_LATER)).isEmpty();
    assertThat(safe.locked()).isEqualTo(2);
  }

  @Test
  void turning_the_other_way_on_a_wrong_third_number_rattles() {
    enterTheFirstTwo(5, 1);
    turnTo(12);

    assertThat(sounds(safe.turn(ONE_NUMBER_ANTICLOCKWISE, NOW))).containsExactly(Sound.SAFE_RATTLE);
    assertThat(safe.locked()).isZero();
  }

  @Test
  void turning_the_other_way_on_the_right_third_number_opens_as_well() {
    enterTheFirstTwo(5, 1);
    turnTo(8);

    assertThat(sounds(safe.turn(ONE_NUMBER_ANTICLOCKWISE, NOW))).containsExactly(Sound.SAFE_OPEN);
    assertThat(safe.isOpen()).isTrue();
  }

  @Test
  void the_safe_opens_after_a_failed_try() {
    enterTheFirstTwo(6, 1);
    turnTo(8);
    safe.rest(A_SECOND_LATER);

    enter(safe, Combination.of(5, 1, 8), A_SECOND_LATER);

    assertThat(safe.isOpen()).isTrue();
  }

  @Test
  void leaving_resets_the_dial_and_the_set_numbers_but_keeps_the_combination() {
    turnBy(5);
    turnBy(-1);
    assertThat(safe.locked()).isEqualTo(1);

    safe.leave();

    assertThat(safe.locked()).isZero();
    assertThat(safe.mark()).isEqualTo(new Angle(0));
    enter(safe, Combination.of(5, 1, 8), NOW);
    assertThat(safe.isOpen()).isTrue();
  }

  @Test
  void the_mark_turns_nine_degrees_per_number() {
    assertThat(safe.mark()).isEqualTo(new Angle(0));

    turnBy(10);

    assertThat(safe.mark()).isEqualTo(new Angle(90));
  }

  @Test
  void an_open_safe_no_longer_turns_or_opens_again() {
    enter(safe, Combination.of(5, 1, 8), NOW);

    assertThat(safe.turn(new Angle(30), A_SECOND_LATER)).isEmpty();
    assertThat(safe.rest(new Moment(20_000))).isEmpty();
  }

  @Test
  void a_rolled_safe_draws_its_combination_by_chance() {
    Safe rolled = Safe.rolled(new FixedRandomness(0));

    enter(rolled, Combination.rolled(new FixedRandomness(0)), NOW);

    assertThat(rolled.isOpen()).isTrue();
  }

  static List<Sound> enter(Safe turned, Combination combination, Moment now) {
    List<Sound> heard = new ArrayList<>();
    Angle step = ONE_NUMBER_CLOCKWISE;
    for (DialNumber number : combination.numbers()) {
      do {
        heard.addAll(sounds(turned.turn(step, now)));
      } while (!turned.dial().equals(number));
      step = new Angle(-step.degrees());
    }
    heard.addAll(sounds(turned.rest(now.plus(new Milliseconds(1000)))));
    return heard;
  }

  private void enterTheFirstTwo(int first, int second) {
    turnTo(first);
    do {
      safe.turn(ONE_NUMBER_ANTICLOCKWISE, NOW);
    } while (!safe.dial().equals(new DialNumber(second)));
  }

  private void turnTo(int number) {
    do {
      safe.turn(ONE_NUMBER_CLOCKWISE, NOW);
    } while (!safe.dial().equals(new DialNumber(number)));
  }

  private void turnBy(int numbers) {
    Angle step = numbers > 0 ? ONE_NUMBER_CLOCKWISE : ONE_NUMBER_ANTICLOCKWISE;
    for (int count = 0; count < Math.abs(numbers); count++) {
      safe.turn(step, NOW);
    }
  }

  private static List<Sound> sounds(List<SoundCue> cues) {
    return cues.stream().map(SoundCue::sound).toList();
  }
}
