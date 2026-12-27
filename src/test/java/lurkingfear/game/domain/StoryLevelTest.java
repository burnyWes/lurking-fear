package lurkingfear.game.domain;

import static org.assertj.core.api.Assertions.assertThat;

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
}
