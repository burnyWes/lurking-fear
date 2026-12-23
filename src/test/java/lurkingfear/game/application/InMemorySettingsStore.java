package lurkingfear.game.application;

import java.util.Optional;
import lurkingfear.game.domain.GameSettings;
import lurkingfear.game.domain.SettingsStore;

final class InMemorySettingsStore implements SettingsStore {

  private Optional<GameSettings> stored = Optional.empty();

  @Override
  public Optional<GameSettings> load() {
    return stored;
  }

  @Override
  public void save(GameSettings settings) {
    stored = Optional.of(settings);
  }

  Optional<GameSettings> stored() {
    return stored;
  }
}
