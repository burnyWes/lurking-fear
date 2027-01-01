package lurkingfear.game.application;

import static org.assertj.core.api.Assertions.assertThat;

import lurkingfear.game.domain.Announcement;
import lurkingfear.game.domain.MedikitUse;
import lurkingfear.game.domain.Mood;
import org.junit.jupiter.api.Test;

class SpokenMedikitTest {

  @Test
  void healing_speaks_no_word() {
    assertThat(SpokenMedikit.of(MedikitUse.HEALED, Mood.SCARY)).isEmpty();
  }

  @Test
  void the_unhurt_say_so_in_their_mood() {
    assertThat(SpokenMedikit.of(MedikitUse.UNHURT, Mood.SCARY).map(Announcement::text))
        .contains("Ich bin unverletzt.");
    assertThat(SpokenMedikit.of(MedikitUse.UNHURT, Mood.CUTE).map(Announcement::text))
        .contains("Mir geht es prima.");
  }

  @Test
  void without_a_medikit_both_moods_say_so_plainly() {
    assertThat(SpokenMedikit.of(MedikitUse.NONE_CARRIED, Mood.SCARY).map(Announcement::text))
        .contains("Ich habe kein Medikit.");
    assertThat(SpokenMedikit.of(MedikitUse.NONE_CARRIED, Mood.CUTE).map(Announcement::text))
        .contains("Ich habe kein Medikit.");
  }

  @Test
  void tells_how_to_use_a_medikit_by_touch_or_key() {
    assertThat(SpokenMedikit.howToUse(ControlScheme.TOUCH))
        .isEqualTo("Mit einem Wisch mit zwei Fingern nach oben benutze ich es.");
    assertThat(SpokenMedikit.howToUse(ControlScheme.KEYBOARD))
        .isEqualTo("Mit der Taste M benutze ich es.");
  }
}
