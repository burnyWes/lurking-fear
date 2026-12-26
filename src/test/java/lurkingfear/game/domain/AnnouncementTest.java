package lurkingfear.game.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

import java.util.List;
import org.junit.jupiter.api.Test;

class AnnouncementTest {

  @Test
  void rejects_blank_text() {
    assertThatIllegalArgumentException().isThrownBy(() -> new Announcement(" "));
  }

  @Test
  void rejects_a_blank_phrase_among_others() {
    assertThatIllegalArgumentException().isThrownBy(() -> Announcement.of("Weiter.", " "));
  }

  @Test
  void rejects_an_announcement_without_phrases() {
    assertThatIllegalArgumentException().isThrownBy(() -> new Announcement(List.of()));
  }

  @Test
  void a_single_text_is_one_phrase() {
    assertThat(new Announcement("Weiter.").phrases()).containsExactly("Weiter.");
  }

  @Test
  void trims_each_phrase() {
    assertThat(Announcement.of("Du bist tot. ", " Neuer Highscore! ").phrases())
        .containsExactly("Du bist tot.", "Neuer Highscore!");
  }

  @Test
  void reads_its_phrases_as_one_text() {
    assertThat(Announcement.of("Schuss,", "Treffer.").text()).isEqualTo("Schuss, Treffer.");
  }

  @Test
  void continues_with_further_phrases() {
    Announcement continued =
        Announcement.of("Optionen.").then(Announcement.of("Zurück.", "Tippe."));

    assertThat(continued.phrases()).containsExactly("Optionen.", "Zurück.", "Tippe.");
  }

  @Test
  void continues_with_a_single_phrase() {
    assertThat(Announcement.of("Pause.").then("Weiter.").phrases())
        .containsExactly("Pause.", "Weiter.");
  }
}
