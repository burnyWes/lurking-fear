package lurkingfear.game.application;

import java.util.Optional;
import lurkingfear.game.domain.Highscore;
import lurkingfear.game.domain.HighscoreStore;

final class InMemoryHighscoreStore implements HighscoreStore {

  private Optional<Highscore> stored = Optional.empty();

  @Override
  public Optional<Highscore> load() {
    return stored;
  }

  @Override
  public void save(Highscore highscore) {
    stored = Optional.of(highscore);
  }

  Optional<Highscore> stored() {
    return stored;
  }
}
