package lurkingfear.game.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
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

  @Test
  void every_level_password_is_unique() {
    List<StoryPassword> passwords =
        Arrays.stream(StoryLevel.values())
            .map(StoryLevel::password)
            .flatMap(Optional::stream)
            .toList();

    assertThat(passwords).doesNotHaveDuplicates();
  }
}
