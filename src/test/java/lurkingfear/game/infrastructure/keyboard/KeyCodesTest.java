package lurkingfear.game.infrastructure.keyboard;

import static org.assertj.core.api.Assertions.assertThat;

import lurkingfear.game.domain.Key;
import org.junit.jupiter.api.Test;

class KeyCodesTest {

  @Test
  void letters_are_read_by_their_position() {
    assertThat(KeyCodes.keyOf("KeyW")).contains(Key.W);
    assertThat(KeyCodes.keyOf("KeyI")).contains(Key.I);
    assertThat(KeyCodes.keyOf("KeyH")).contains(Key.H);
    assertThat(KeyCodes.keyOf("KeyM")).contains(Key.M);
  }

  @Test
  void both_shift_keys_are_shift() {
    assertThat(KeyCodes.keyOf("ShiftLeft")).contains(Key.SHIFT);
    assertThat(KeyCodes.keyOf("ShiftRight")).contains(Key.SHIFT);
  }

  @Test
  void arrows_space_enter_and_escape_are_known() {
    assertThat(KeyCodes.keyOf("ArrowLeft")).contains(Key.ARROW_LEFT);
    assertThat(KeyCodes.keyOf("ArrowDown")).contains(Key.ARROW_DOWN);
    assertThat(KeyCodes.keyOf("Space")).contains(Key.SPACE);
    assertThat(KeyCodes.keyOf("Enter")).contains(Key.ENTER);
    assertThat(KeyCodes.keyOf("NumpadEnter")).contains(Key.ENTER);
    assertThat(KeyCodes.keyOf("Escape")).contains(Key.ESCAPE);
  }

  @Test
  void other_keys_are_ignored() {
    assertThat(KeyCodes.keyOf("F5")).isEmpty();
    assertThat(KeyCodes.keyOf("KeyQ")).isEmpty();
  }
}
