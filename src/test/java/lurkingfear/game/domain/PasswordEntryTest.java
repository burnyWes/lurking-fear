package lurkingfear.game.domain;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class PasswordEntryTest {

  private final PasswordEntry entry = new PasswordEntry();

  @Test
  void shows_the_entered_strokes_and_a_gap_for_each_missing_one() {
    assertThat(entry.shown()).isEqualTo("_ _ _ _");

    assertThat(entry.add(PasswordStroke.LEFT)).isEmpty();
    assertThat(entry.shown()).isEqualTo("← _ _ _");

    assertThat(entry.add(PasswordStroke.UP)).isEmpty();
    assertThat(entry.shown()).isEqualTo("← ↑ _ _");

    assertThat(entry.add(PasswordStroke.RIGHT)).isEmpty();
    assertThat(entry.shown()).isEqualTo("← ↑ → _");
    assertThat(entry.entered())
        .containsExactly(PasswordStroke.LEFT, PasswordStroke.UP, PasswordStroke.RIGHT);
  }

  @Test
  void the_fourth_stroke_completes_the_password_and_empties_the_entry() {
    entry.add(PasswordStroke.LEFT);
    entry.add(PasswordStroke.UP);
    entry.add(PasswordStroke.RIGHT);

    assertThat(entry.add(PasswordStroke.RIGHT))
        .contains(
            StoryPassword.of(
                PasswordStroke.LEFT,
                PasswordStroke.UP,
                PasswordStroke.RIGHT,
                PasswordStroke.RIGHT));
    assertThat(entry.shown()).isEqualTo("_ _ _ _");
    assertThat(entry.entered()).isEmpty();
  }

  @Test
  void clearing_forgets_the_entered_strokes() {
    entry.add(PasswordStroke.DOWN);

    entry.clear();

    assertThat(entry.shown()).isEqualTo("_ _ _ _");
  }
}
