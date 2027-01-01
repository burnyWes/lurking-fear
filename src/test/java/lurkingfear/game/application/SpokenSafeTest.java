package lurkingfear.game.application;

import static org.assertj.core.api.Assertions.assertThat;

import lurkingfear.game.domain.Mood;
import lurkingfear.game.domain.StoryLevel;
import org.junit.jupiter.api.Test;

class SpokenSafeTest {

  @Test
  void the_safe_in_level_three_holds_the_cellar_key_that_leads_out_of_the_building() {
    assertThat(
            SpokenSafe.openedIn(
                    new PlayedLevel.Story(StoryLevel.THREE, StoryArrival.REACHED), Mood.SCARY)
                .text())
        .isEqualTo(
            "Der Tresor ist offen. Darin liegt ein Schlüssel an einem Anhänger mit einem"
                + " eingeprägten K. Das ist der Kellerschlüssel! Damit komme ich durch die"
                + " Hintertür im Keller endlich raus aus diesem Gebäude. Jetzt schnell zur"
                + " Kellertür.");
  }

  @Test
  void the_cute_safe_in_level_three_holds_the_cellar_key_too() {
    assertThat(
            SpokenSafe.openedIn(
                    new PlayedLevel.Story(StoryLevel.THREE, StoryArrival.REACHED), Mood.CUTE)
                .text())
        .isEqualTo(
            "Der Tresor ist offen. Darin liegt ein Schlüssel an einem Plüschherz mit einem"
                + " aufgestickten K. Das ist der Kellerschlüssel! Damit komme ich durch die"
                + " Hintertür im Keller endlich raus aus diesem Gebäude. Jetzt schnell zur"
                + " Kellertür, bevor mich noch jemand verknuddelt.");
  }

  @Test
  void any_other_safe_just_holds_a_key() {
    assertThat(
            SpokenSafe.openedIn(
                    new PlayedLevel.Story(StoryLevel.SAFE_TEST, StoryArrival.LOADED), Mood.SCARY)
                .text())
        .isEqualTo("Der Tresor ist offen. Darin liegt ein Schlüssel.");
  }
}
