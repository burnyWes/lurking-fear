package lurkingfear.game.domain;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class HeldKeysTest {

  private final HeldKeys keys = new HeldKeys();

  @Test
  void a_first_press_is_new() {
    assertThat(keys.press(Key.SPACE)).isTrue();
    assertThat(keys.isHeld(Key.SPACE)).isTrue();
  }

  @Test
  void pressing_again_without_releasing_is_no_new_press() {
    keys.press(Key.SPACE);

    assertThat(keys.press(Key.SPACE)).isFalse();
  }

  @Test
  void a_released_key_is_no_longer_held_and_can_be_pressed_anew() {
    keys.press(Key.SPACE);
    keys.release(Key.SPACE);

    assertThat(keys.isHeld(Key.SPACE)).isFalse();
    assertThat(keys.press(Key.SPACE)).isTrue();
  }

  @Test
  void releasing_all_empties_everything() {
    keys.press(Key.ARROW_LEFT);
    keys.press(Key.ARROW_UP);
    keys.press(Key.W);

    keys.releaseAll();

    assertThat(keys.isHeld(Key.ARROW_LEFT)).isFalse();
    assertThat(keys.turn()).isEmpty();
    assertThat(keys.walkDirection()).isEmpty();
    assertThat(keys.mapShift().isNone()).isTrue();
  }

  @Test
  void no_turn_without_an_arrow_to_the_side() {
    keys.press(Key.ARROW_UP);

    assertThat(keys.turn()).isEmpty();
  }

  @Test
  void a_single_arrow_turns_its_way() {
    keys.press(Key.ARROW_LEFT);

    assertThat(keys.turn()).contains(Turn.LEFT);
  }

  @Test
  void the_last_pressed_turn_wins_and_releasing_it_gives_way_to_the_other() {
    keys.press(Key.ARROW_LEFT);
    keys.press(Key.ARROW_RIGHT);

    assertThat(keys.turn()).contains(Turn.RIGHT);

    keys.release(Key.ARROW_RIGHT);

    assertThat(keys.turn()).contains(Turn.LEFT);
  }

  @Test
  void the_last_pressed_walk_direction_wins_and_releasing_it_gives_way_to_the_other() {
    keys.press(Key.ARROW_DOWN);
    keys.press(Key.ARROW_UP);

    assertThat(keys.walkDirection()).contains(WalkDirection.FORWARD);

    keys.release(Key.ARROW_UP);

    assertThat(keys.walkDirection()).contains(WalkDirection.BACKWARD);
  }

  @Test
  void arrow_up_zooms_in_and_arrow_down_out() {
    keys.press(Key.ARROW_UP);
    assertThat(keys.zoomDirection()).contains(ZoomDirection.IN);

    keys.press(Key.ARROW_DOWN);
    assertThat(keys.zoomDirection()).contains(ZoomDirection.OUT);
  }

  @Test
  void w_and_d_together_shift_the_map_ahead_and_to_the_right() {
    keys.press(Key.W);
    keys.press(Key.D);

    assertThat(keys.mapShift()).isEqualTo(new MapShift(1, 1));
  }

  @Test
  void a_and_d_together_cancel_out() {
    keys.press(Key.A);
    keys.press(Key.D);

    assertThat(keys.mapShift()).isEqualTo(new MapShift(0, 0));
  }

  @Test
  void s_and_a_shift_the_map_back_and_to_the_left() {
    keys.press(Key.S);
    keys.press(Key.A);

    assertThat(keys.mapShift()).isEqualTo(new MapShift(-1, -1));
  }
}
