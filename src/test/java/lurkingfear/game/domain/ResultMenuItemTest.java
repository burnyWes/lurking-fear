package lurkingfear.game.domain;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class ResultMenuItemTest {

  @Test
  void without_the_random_menu_retry_lies_left_of_the_main_menu() {
    assertThat(ResultMenuItem.fromLeftToRight(false))
        .containsExactly(ResultMenuItem.RETRY, ResultMenuItem.MAIN_MENU);
  }

  @Test
  void with_the_random_menu_it_lies_between_retry_and_the_main_menu() {
    assertThat(ResultMenuItem.fromLeftToRight(true))
        .containsExactly(
            ResultMenuItem.RETRY, ResultMenuItem.RANDOM_MENU, ResultMenuItem.MAIN_MENU);
  }
}
