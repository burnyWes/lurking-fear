package lurkingfear.game.domain;

import java.util.Optional;

public enum Barrier {
  WALL(true),
  MEDIUM(true),
  SMALL(false);

  private static final char DRAWN_SMALL = 's';
  private static final char DRAWN_MEDIUM = 'm';

  private final boolean blocksSight;

  Barrier(boolean blocksSight) {
    this.blocksSight = blocksSight;
  }

  public boolean blocksSight() {
    return blocksSight;
  }

  static Optional<Barrier> drawnAs(char symbol) {
    return switch (symbol) {
      case DRAWN_SMALL -> Optional.of(SMALL);
      case DRAWN_MEDIUM -> Optional.of(MEDIUM);
      default -> Optional.empty();
    };
  }
}
