package lurkingfear.game.domain;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

public record RecordScreen(
    String heading,
    Optional<RecordRow> highlight,
    List<RecordRow> rows,
    Optional<ButtonSlot> buttonSlot)
    implements Screen {

  public RecordScreen {
    ShownText.require(heading, "a record heading");
    Objects.requireNonNull(highlight);
    Objects.requireNonNull(buttonSlot);
    if (rows.isEmpty()) {
      throw new IllegalArgumentException("a record needs rows");
    }
    rows = List.copyOf(rows);
  }

  public RecordScreen(String heading, Optional<RecordRow> highlight, List<RecordRow> rows) {
    this(heading, highlight, rows, Optional.empty());
  }

  public RecordScreen(String heading, List<RecordRow> rows) {
    this(heading, Optional.empty(), rows);
  }
}
