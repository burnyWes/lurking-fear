package lurkingfear.game.domain;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

public record RecordScreen(String heading, Optional<RecordRow> highlight, List<RecordRow> rows)
    implements Screen {

  public RecordScreen {
    ShownText.require(heading, "a record heading");
    Objects.requireNonNull(highlight);
    if (rows.isEmpty()) {
      throw new IllegalArgumentException("a record needs rows");
    }
    rows = List.copyOf(rows);
  }

  public RecordScreen(String heading, List<RecordRow> rows) {
    this(heading, Optional.empty(), rows);
  }
}
