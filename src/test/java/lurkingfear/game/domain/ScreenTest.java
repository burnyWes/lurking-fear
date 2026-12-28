package lurkingfear.game.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class ScreenTest {

  @Test
  void a_menu_screen_needs_a_heading() {
    assertThatIllegalArgumentException().isThrownBy(() -> new MenuScreen(" ", Optional.empty()));
  }

  @Test
  void a_map_screen_needs_a_heading() {
    MapPicture picture =
        new ExploredMap(Arena.drawn(List.of("0")), Optional.empty())
            .picture(new Position(0.5, 0.5), new Angle(0), MapView.standard());

    assertThatIllegalArgumentException()
        .isThrownBy(() -> new MapScreen(" ", Optional.empty(), picture));
  }

  @Test
  void a_notice_screen_needs_a_heading_and_a_notice() {
    assertThatIllegalArgumentException().isThrownBy(() -> new NoticeScreen(" ", "Hinweis"));
    assertThatIllegalArgumentException().isThrownBy(() -> new NoticeScreen("Highscore", " "));
  }

  @Test
  void a_briefing_screen_needs_a_heading_paragraphs_a_prompt_and_a_reading_pace() {
    List<String> paragraphs = List.of("Du stehst im Gang.");

    assertThatIllegalArgumentException()
        .isThrownBy(() -> new BriefingScreen(" ", paragraphs, "Tippe.", SpeechRate.NORMAL));
    assertThatIllegalArgumentException()
        .isThrownBy(() -> new BriefingScreen("Arcade", List.of(), "Tippe.", SpeechRate.NORMAL));
    assertThatIllegalArgumentException()
        .isThrownBy(() -> new BriefingScreen("Arcade", List.of(" "), "Tippe.", SpeechRate.NORMAL));
    assertThatIllegalArgumentException()
        .isThrownBy(() -> new BriefingScreen("Arcade", paragraphs, " ", SpeechRate.NORMAL));
    assertThatIllegalArgumentException()
        .isThrownBy(() -> new BriefingScreen("Arcade", paragraphs, "Tippe.", null));
  }

  @Test
  void a_briefing_screen_keeps_its_paragraphs_unchanged() {
    List<String> paragraphs = new ArrayList<>(List.of("Du stehst im Gang."));
    BriefingScreen screen = new BriefingScreen("Arcade", paragraphs, "Tippe.", SpeechRate.NORMAL);

    paragraphs.add("Noch ein Absatz.");

    assertThat(screen.paragraphs()).containsExactly("Du stehst im Gang.");
  }

  @Test
  void a_record_screen_needs_a_heading_and_rows() {
    List<RecordRow> rows = List.of(new RecordRow("Zombies", "12"));

    assertThatIllegalArgumentException().isThrownBy(() -> new RecordScreen(" ", rows));
    assertThatIllegalArgumentException().isThrownBy(() -> new RecordScreen("Highscore", List.of()));
  }

  @Test
  void a_record_screen_keeps_its_rows_unchanged() {
    List<RecordRow> rows = new ArrayList<>(List.of(new RecordRow("Zombies", "12")));
    RecordScreen screen = new RecordScreen("Highscore", rows);

    rows.add(new RecordRow("Dauer", "3:24"));

    assertThat(screen.rows()).containsExactly(new RecordRow("Zombies", "12"));
  }
}
