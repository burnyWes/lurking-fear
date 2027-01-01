package lurkingfear.game.application;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class SpokenPauseFindAreasTest {

  @Test
  void counts_the_areas_where_something_still_lies() {
    assertThat(SpokenPause.findAreas(2).text()).isEqualTo("In 2 Bereichen liegt noch etwas.");
    assertThat(SpokenPause.findAreas(1).text()).isEqualTo("In einem Bereich liegt noch etwas.");
    assertThat(SpokenPause.findAreas(0).text()).isEqualTo("Hier liegt nichts mehr.");
  }
}
