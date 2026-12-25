package lurkingfear.game.domain;

import java.util.List;

public record RecordScreen(String heading, List<RecordRow> rows) implements Screen {

  public RecordScreen {
    ShownText.require(heading, "a record heading");
    if (rows.isEmpty()) {
      throw new IllegalArgumentException("a record needs rows");
    }
    rows = List.copyOf(rows);
  }
}
