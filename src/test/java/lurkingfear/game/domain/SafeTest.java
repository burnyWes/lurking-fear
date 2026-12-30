package lurkingfear.game.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class SafeTest {

  private static final Angle ONE_NUMBER_CLOCKWISE = new Angle(6);
  private static final Angle ONE_NUMBER_ANTICLOCKWISE = new Angle(-6);

  private final Safe safe = new Safe(Combination.of(5, 1, 8));

  @Test
  void six_degrees_tick_once_and_eighteen_degrees_three_times() {
    assertThat(sounds(safe.turn(ONE_NUMBER_CLOCKWISE))).containsExactly(Sound.SAFE_TICK);
    assertThat(sounds(safe.turn(new Angle(18))))
        .containsExactly(Sound.SAFE_TICK, Sound.SAFE_TICK, Sound.SAFE_TICK);
  }

  @Test
  void leftover_degrees_add_up_to_the_next_number() {
    assertThat(safe.turn(new Angle(4))).isEmpty();
    assertThat(sounds(safe.turn(new Angle(2)))).containsExactly(Sound.SAFE_TICK);
    assertThat(safe.mark()).isEqualTo(new Angle(9));
  }

  @Test
  void the_wanted_number_clunks_instead_of_ticking_when_reached_or_passed() {
    assertThat(sounds(safe.turn(new Angle(42))))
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

    assertThat(sounds(turnedTheOtherWay.turn(new Angle(-18))))
        .containsExactly(Sound.SAFE_TICK, Sound.SAFE_TICK, Sound.SAFE_CLUNK);
  }

  @Test
  void turning_back_by_one_number_sets_nothing() {
    turnBy(5);

    assertThat(sounds(safe.turn(ONE_NUMBER_ANTICLOCKWISE))).containsExactly(Sound.SAFE_TICK);
    assertThat(safe.locked()).isZero();
  }

  @Test
  void turning_back_by_two_numbers_sets_the_number_where_the_turn_began() {
    turnBy(5);
    safe.turn(ONE_NUMBER_ANTICLOCKWISE);

    assertThat(sounds(safe.turn(ONE_NUMBER_ANTICLOCKWISE)))
        .containsExactly(Sound.SAFE_TICK, Sound.SAFE_LOCK);
    assertThat(safe.locked()).isEqualTo(1);
  }

  @Test
  void wobbling_back_and_forth_by_one_number_sets_nothing() {
    turnBy(5);
    safe.turn(ONE_NUMBER_ANTICLOCKWISE);
    safe.turn(ONE_NUMBER_CLOCKWISE);
    safe.turn(ONE_NUMBER_ANTICLOCKWISE);
    safe.turn(ONE_NUMBER_CLOCKWISE);

    assertThat(safe.locked()).isZero();
  }

  @Test
  void the_right_three_numbers_open_the_safe() {
    List<Sound> heard = enter(5, 1, 8);

    assertThat(heard).endsWith(Sound.SAFE_OPEN);
    assertThat(heard).doesNotContain(Sound.SAFE_RATTLE);
    assertThat(safe.isOpen()).isTrue();
  }

  @Test
  void a_wrong_third_number_rattles_and_resets_the_dial() {
    List<Sound> heard = enter(5, 1, 12);

    assertThat(heard).endsWith(Sound.SAFE_RATTLE);
    assertThat(safe.isOpen()).isFalse();
    assertThat(safe.locked()).isZero();
    assertThat(safe.mark()).isEqualTo(new Angle(0));
  }

  @Test
  void a_wrong_first_number_is_only_judged_after_the_third() {
    List<Sound> heard = enter(6, 1, 8);

    assertThat(heard).endsWith(Sound.SAFE_RATTLE);
    assertThat(heard.stream().filter(sound -> sound == Sound.SAFE_LOCK)).hasSize(2);
  }

  @Test
  void the_safe_opens_after_a_failed_try() {
    enter(5, 1, 12);

    enter(5, 1, 8);

    assertThat(safe.isOpen()).isTrue();
  }

  @Test
  void leaving_resets_the_dial_and_the_set_numbers_but_keeps_the_combination() {
    turnBy(5);
    turnBy(-2);
    assertThat(safe.locked()).isEqualTo(1);

    safe.leave();

    assertThat(safe.locked()).isZero();
    assertThat(safe.mark()).isEqualTo(new Angle(0));
    enter(5, 1, 8);
    assertThat(safe.isOpen()).isTrue();
  }

  @Test
  void the_mark_turns_nine_degrees_per_number() {
    assertThat(safe.mark()).isEqualTo(new Angle(0));

    turnBy(10);

    assertThat(safe.mark()).isEqualTo(new Angle(90));
  }

  @Test
  void an_open_safe_no_longer_turns() {
    enter(5, 1, 8);

    assertThat(safe.turn(new Angle(30))).isEmpty();
  }

  @Test
  void after_setting_a_number_the_dial_may_turn_either_way() {
    turnBy(5);
    turnBy(-2);

    turnBy(2);
    turnBy(-1);

    assertThat(safe.locked()).isEqualTo(1);
  }

  @Test
  void a_rolled_safe_draws_its_combination_by_chance() {
    Safe rolled = Safe.rolled(new FixedRandomness(0));

    enter(rolled, Combination.rolled(new FixedRandomness(0)));

    assertThat(rolled.isOpen()).isTrue();
  }

  private List<Sound> enter(int... numbers) {
    return enter(safe, Combination.of(numbers));
  }

  static List<Sound> enter(Safe turned, Combination combination) {
    List<Sound> heard = new ArrayList<>();
    for (DialNumber number : combination.numbers()) {
      while (!turned.dial().equals(number)) {
        heard.addAll(turnBy(turned, 1));
      }
      heard.addAll(turnBy(turned, -2));
    }
    return heard;
  }

  private void turnBy(int numbers) {
    turnBy(safe, numbers);
  }

  private static List<Sound> turnBy(Safe turned, int numbers) {
    List<Sound> heard = new ArrayList<>();
    Angle step = numbers > 0 ? ONE_NUMBER_CLOCKWISE : ONE_NUMBER_ANTICLOCKWISE;
    for (int count = 0; count < Math.abs(numbers); count++) {
      heard.addAll(sounds(turned.turn(step)));
    }
    return heard;
  }

  private static List<Sound> sounds(List<SoundCue> cues) {
    return cues.stream().map(SoundCue::sound).toList();
  }
}
