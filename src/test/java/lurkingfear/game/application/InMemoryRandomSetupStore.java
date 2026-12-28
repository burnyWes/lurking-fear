package lurkingfear.game.application;

import java.util.Optional;
import lurkingfear.game.domain.RandomSetup;
import lurkingfear.game.domain.RandomSetupStore;

final class InMemoryRandomSetupStore implements RandomSetupStore {

  private Optional<RandomSetup> stored = Optional.empty();

  @Override
  public Optional<RandomSetup> load() {
    return stored;
  }

  @Override
  public void save(RandomSetup setup) {
    stored = Optional.of(setup);
  }

  Optional<RandomSetup> stored() {
    return stored;
  }
}
