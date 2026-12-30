package lurkingfear.game.domain;

import java.util.Optional;

public final class Goals {

  private final Optional<Tile> safe;
  private final Optional<Tile> exit;
  private boolean safeOpen;

  public Goals(Optional<Tile> safe, Optional<Tile> exit) {
    this.safe = safe;
    this.exit = exit;
  }

  public Optional<Tile> current() {
    return closedSafe().or(() -> exit);
  }

  public boolean isSafeAt(Tile tile) {
    return closedSafe().filter(tile::equals).isPresent();
  }

  public boolean isOpenExitAt(Tile tile) {
    return closedSafe().isEmpty() && exit.filter(tile::equals).isPresent();
  }

  public void safeOpened() {
    safeOpen = true;
  }

  private Optional<Tile> closedSafe() {
    return safe.filter(tile -> !safeOpen);
  }
}
