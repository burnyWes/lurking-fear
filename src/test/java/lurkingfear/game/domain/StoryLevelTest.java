package lurkingfear.game.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class StoryLevelTest {

  @Test
  void level_one_leads_to_level_two_and_level_two_to_no_further_level() {
    assertThat(StoryLevel.ONE.next()).contains(StoryLevel.TWO);
    assertThat(StoryLevel.TWO.next()).isEmpty();
  }

  @Test
  void each_level_knows_its_number_and_its_arena() {
    assertThat(StoryLevel.ONE.number()).isEqualTo(1);
    assertThat(StoryLevel.TWO.number()).isEqualTo(2);
    assertThat(StoryLevel.ONE.arena()).isEqualTo(Arena.storyLevelOne());
    assertThat(StoryLevel.TWO.arena()).isEqualTo(Arena.storyLevelTwo());
  }

  @Test
  void level_one_has_no_password_and_level_two_left_up_right_right() {
    assertThat(StoryLevel.ONE.password()).isEmpty();
    assertThat(StoryLevel.TWO.password())
        .contains(
            StoryPassword.of(
                PasswordStroke.LEFT,
                PasswordStroke.UP,
                PasswordStroke.RIGHT,
                PasswordStroke.RIGHT));
  }

  @Test
  void every_level_after_the_first_has_its_own_password() {
    List<StoryLevel> later = Arrays.stream(StoryLevel.values()).skip(1).toList();

    assertThat(later).allSatisfy(level -> assertThat(level.password()).isPresent());
    assertThat(later.stream().map(StoryLevel::password).distinct()).hasSameSizeAs(later);
  }

  @Test
  void a_password_unlocks_its_level_and_an_unknown_one_nothing() {
    for (StoryLevel level : StoryLevel.values()) {
      level
          .password()
          .ifPresent(password -> assertThat(StoryLevel.unlockedBy(password)).contains(level));
    }
    assertThat(
            StoryLevel.unlockedBy(
                StoryPassword.of(
                    PasswordStroke.DOWN,
                    PasswordStroke.DOWN,
                    PasswordStroke.DOWN,
                    PasswordStroke.DOWN)))
        .isEqualTo(Optional.empty());
  }
}
