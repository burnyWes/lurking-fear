package lurkingfear.game.application;

import java.util.Optional;
import lurkingfear.game.domain.AudioSettings;
import lurkingfear.game.domain.SettingsStore;

final class InMemorySettingsStore implements SettingsStore {

  private Optional<AudioSettings> stored = Optional.empty();

  @Override
  public Optional<AudioSettings> load() {
    return stored;
  }

  @Override
  public void save(AudioSettings settings) {
    stored = Optional.of(settings);
  }

  Optional<AudioSettings> stored() {
    return stored;
  }
}
