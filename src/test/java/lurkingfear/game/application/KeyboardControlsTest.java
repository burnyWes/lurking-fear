package lurkingfear.game.application;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Optional;
import lurkingfear.game.domain.Key;
import org.junit.jupiter.api.Test;

class KeyboardControlsTest {

  @Test
  void enter_and_space_confirm_in_every_menu() {
    for (KeyContext context :
        new KeyContext[] {
          KeyContext.SPLASH,
          KeyContext.AWAITING,
          KeyContext.MAIN_MENU,
          KeyContext.ADJUSTABLE_MENU,
          KeyContext.PLAIN_MENU,
          KeyContext.PAUSE
        }) {
      assertThat(command(Key.ENTER, context)).contains(KeyCommand.CONFIRM);
      assertThat(command(Key.SPACE, context)).contains(KeyCommand.CONFIRM);
    }
  }

  @Test
  void i_informs_everywhere() {
    for (KeyContext context : KeyContext.values()) {
      assertThat(command(Key.I, context)).contains(KeyCommand.INFORM);
    }
  }

  @Test
  void escape_goes_back_in_menus_confirms_while_awaiting_and_does_nothing_at_the_start() {
    assertThat(command(Key.ESCAPE, KeyContext.MAIN_MENU)).contains(KeyCommand.BACK);
    assertThat(command(Key.ESCAPE, KeyContext.ADJUSTABLE_MENU)).contains(KeyCommand.BACK);
    assertThat(command(Key.ESCAPE, KeyContext.PLAIN_MENU)).contains(KeyCommand.BACK);
    assertThat(command(Key.ESCAPE, KeyContext.AWAITING)).contains(KeyCommand.CONFIRM);
    assertThat(command(Key.ESCAPE, KeyContext.SPLASH)).isEmpty();
  }

  @Test
  void the_side_arrows_step_through_menus() {
    assertThat(command(Key.ARROW_LEFT, KeyContext.MAIN_MENU)).contains(KeyCommand.STEP_LEFT);
    assertThat(command(Key.ARROW_RIGHT, KeyContext.PLAIN_MENU)).contains(KeyCommand.STEP_RIGHT);
    assertThat(command(Key.ARROW_RIGHT, KeyContext.ADJUSTABLE_MENU))
        .contains(KeyCommand.STEP_RIGHT);
    assertThat(command(Key.ARROW_LEFT, KeyContext.PAUSE)).contains(KeyCommand.STEP_LEFT);
    assertThat(command(Key.ARROW_LEFT, KeyContext.SPLASH)).isEmpty();
  }

  @Test
  void up_and_down_raise_and_lower_only_in_adjustable_menus() {
    assertThat(command(Key.ARROW_UP, KeyContext.ADJUSTABLE_MENU)).contains(KeyCommand.RAISE);
    assertThat(command(Key.ARROW_DOWN, KeyContext.ADJUSTABLE_MENU)).contains(KeyCommand.LOWER);
    assertThat(command(Key.ARROW_UP, KeyContext.MAIN_MENU)).isEmpty();
    assertThat(command(Key.ARROW_DOWN, KeyContext.PLAIN_MENU)).isEmpty();
  }

  @Test
  void repetitions_only_raise_and_lower() {
    assertThat(KeyboardControls.commandFor(Key.ARROW_UP, KeyContext.ADJUSTABLE_MENU, true))
        .contains(KeyCommand.RAISE);
    assertThat(KeyboardControls.commandFor(Key.ARROW_DOWN, KeyContext.ADJUSTABLE_MENU, true))
        .contains(KeyCommand.LOWER);
    assertThat(KeyboardControls.commandFor(Key.ARROW_RIGHT, KeyContext.MAIN_MENU, true)).isEmpty();
    assertThat(KeyboardControls.commandFor(Key.ENTER, KeyContext.MAIN_MENU, true)).isEmpty();
    assertThat(KeyboardControls.commandFor(Key.SPACE, KeyContext.ROUND, true)).isEmpty();
  }

  @Test
  void the_round_shoots_reloads_switches_and_pauses() {
    assertThat(command(Key.SPACE, KeyContext.ROUND)).contains(KeyCommand.SHOOT);
    assertThat(command(Key.R, KeyContext.ROUND)).contains(KeyCommand.RELOAD);
    assertThat(command(Key.C, KeyContext.ROUND)).contains(KeyCommand.SWITCH_WEAPON);
    assertThat(command(Key.M, KeyContext.ROUND)).contains(KeyCommand.USE_MEDIKIT);
    assertThat(command(Key.M, KeyContext.PAUSE)).isEmpty();
    assertThat(command(Key.M, KeyContext.MAIN_MENU)).isEmpty();
    assertThat(command(Key.ESCAPE, KeyContext.ROUND)).contains(KeyCommand.PAUSE);
    assertThat(command(Key.ENTER, KeyContext.ROUND)).isEmpty();
  }

  @Test
  void held_keys_give_no_command_in_the_round() {
    assertThat(command(Key.ARROW_UP, KeyContext.ROUND)).isEmpty();
    assertThat(command(Key.ARROW_DOWN, KeyContext.ROUND)).isEmpty();
    assertThat(command(Key.ARROW_LEFT, KeyContext.ROUND)).isEmpty();
    assertThat(command(Key.SHIFT, KeyContext.ROUND)).isEmpty();
  }

  @Test
  void the_pause_continues_on_escape_and_describes_on_u() {
    assertThat(command(Key.ESCAPE, KeyContext.PAUSE)).contains(KeyCommand.BACK);
    assertThat(command(Key.U, KeyContext.PAUSE)).contains(KeyCommand.DESCRIBE_SURROUNDINGS);
    assertThat(command(Key.W, KeyContext.PAUSE)).isEmpty();
    assertThat(command(Key.ARROW_UP, KeyContext.PAUSE)).isEmpty();
    assertThat(command(Key.U, KeyContext.ROUND)).isEmpty();
  }

  @Test
  void the_password_entry_takes_arrows_as_strokes_and_cancels_on_escape() {
    assertThat(command(Key.ARROW_UP, KeyContext.PASSWORD_ENTRY)).contains(KeyCommand.STROKE_UP);
    assertThat(command(Key.ARROW_DOWN, KeyContext.PASSWORD_ENTRY)).contains(KeyCommand.STROKE_DOWN);
    assertThat(command(Key.ARROW_LEFT, KeyContext.PASSWORD_ENTRY)).contains(KeyCommand.STROKE_LEFT);
    assertThat(command(Key.ARROW_RIGHT, KeyContext.PASSWORD_ENTRY))
        .contains(KeyCommand.STROKE_RIGHT);
    assertThat(command(Key.ESCAPE, KeyContext.PASSWORD_ENTRY)).contains(KeyCommand.BACK);
    assertThat(command(Key.ENTER, KeyContext.PASSWORD_ENTRY)).isEmpty();
  }

  @Test
  void holding_an_arrow_in_the_password_entry_enters_no_further_stroke() {
    for (Key arrow : new Key[] {Key.ARROW_UP, Key.ARROW_DOWN, Key.ARROW_LEFT, Key.ARROW_RIGHT}) {
      assertThat(KeyboardControls.commandFor(arrow, KeyContext.PASSWORD_ENTRY, true)).isEmpty();
    }
  }

  @Test
  void the_safe_turns_on_the_side_arrows_leaves_on_arrow_down_and_pauses_on_escape() {
    assertThat(command(Key.ARROW_LEFT, KeyContext.SAFE)).contains(KeyCommand.TURN_DIAL_LEFT);
    assertThat(command(Key.ARROW_RIGHT, KeyContext.SAFE)).contains(KeyCommand.TURN_DIAL_RIGHT);
    assertThat(command(Key.ARROW_DOWN, KeyContext.SAFE)).contains(KeyCommand.LEAVE_SAFE);
    assertThat(command(Key.ESCAPE, KeyContext.SAFE)).contains(KeyCommand.PAUSE);
    assertThat(command(Key.ARROW_UP, KeyContext.SAFE)).isEmpty();
    assertThat(command(Key.ENTER, KeyContext.SAFE)).isEmpty();
  }

  @Test
  void holding_a_side_arrow_keeps_turning_the_dial() {
    assertThat(KeyboardControls.commandFor(Key.ARROW_LEFT, KeyContext.SAFE, true))
        .contains(KeyCommand.TURN_DIAL_LEFT);
    assertThat(KeyboardControls.commandFor(Key.ARROW_RIGHT, KeyContext.SAFE, true))
        .contains(KeyCommand.TURN_DIAL_RIGHT);
    assertThat(KeyboardControls.commandFor(Key.ARROW_DOWN, KeyContext.SAFE, true)).isEmpty();
  }

  private static Optional<KeyCommand> command(Key key, KeyContext context) {
    return KeyboardControls.commandFor(key, context, false);
  }

  @Test
  void h_repeats_the_last_hint_only_in_the_pause() {
    assertThat(command(Key.H, KeyContext.PAUSE)).contains(KeyCommand.REPEAT_HINT);
    assertThat(command(Key.H, KeyContext.ROUND)).isEmpty();
    assertThat(command(Key.H, KeyContext.MAIN_MENU)).isEmpty();
    assertThat(command(Key.H, KeyContext.SAFE)).isEmpty();
  }
}
