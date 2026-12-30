package lurkingfear.game.domain;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class StoryMenuItemTest {

  @Test
  void lists_back_load_and_new_game_from_left_to_right_with_the_new_game_in_front() {
    assertThat(StoryMenuItem.fromLeftToRight())
        .containsExactly(StoryMenuItem.BACK, StoryMenuItem.LOAD, StoryMenuItem.NEW_GAME);
    assertThat(StoryMenuItem.front()).isEqualTo(StoryMenuItem.NEW_GAME);
  }
}
