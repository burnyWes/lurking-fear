package lurkingfear.game.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

import java.util.List;
import org.junit.jupiter.api.Test;

class StoryPasswordTest {

  @Test
  void is_shown_as_arrows() {
    assertThat(
            StoryPassword.of(
                    PasswordStroke.LEFT,
                    PasswordStroke.UP,
                    PasswordStroke.RIGHT,
                    PasswordStroke.RIGHT)
                .shown())
        .isEqualTo("← ↑ → →");
  }

  @Test
  void needs_exactly_four_strokes() {
    assertThatIllegalArgumentException()
        .isThrownBy(
            () -> StoryPassword.of(PasswordStroke.UP, PasswordStroke.UP, PasswordStroke.UP));
    assertThatIllegalArgumentException()
        .isThrownBy(() ->
            StoryPassword.of(
                PasswordStroke.UP,
                PasswordStroke.UP,
                PasswordStroke.UP,
                PasswordStroke.UP,
                PasswordStroke.UP));
    assertThatIllegalArgumentException().isThrownBy(() -> new StoryPassword(null));
  }

  @Test
  void equals_another_with_the_same_strokes() {
    assertThat(
            new StoryPassword(
                List.of(
                    PasswordStroke.DOWN,
                    PasswordStroke.UP,
                    PasswordStroke.DOWN,
                    PasswordStroke.UP)))
        .isEqualTo(
            StoryPassword.of(
                PasswordStroke.DOWN, PasswordStroke.UP, PasswordStroke.DOWN, PasswordStroke.UP));
  }
}
