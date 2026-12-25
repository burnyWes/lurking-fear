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
  void a_result_screen_needs_a_heading() {
    assertThatIllegalArgumentException().isThrownBy(() -> new ResultScreen(""));
  }

  @Test
  void a_notice_screen_needs_a_heading_and_a_notice() {
    assertThatIllegalArgumentException().isThrownBy(() -> new NoticeScreen(" ", "Hinweis"));
    assertThatIllegalArgumentException().isThrownBy(() -> new NoticeScreen("Highscore", " "));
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
