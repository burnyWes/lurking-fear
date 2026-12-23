package lurkingfear.game.domain;

import java.util.Optional;

public interface SettingsStore {

  Optional<AudioSettings> load();

  void save(AudioSettings settings);
}
